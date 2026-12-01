/*
 * ======================================================================================
 * Language / Stack   : Java 21 · Spring Boot 3.3 · Spring Security 6 (OAuth2 resource server) · Spring Data JPA · PostgreSQL 16 · Maven · Docker
 * Tool               : Claude (Anthropic), model claude-opus-5-5, Claude Code-based agentic session
 * Prompt Summary     : "You're a security engineer hardening an existing codebase. Fix the security flaws without
 *                      adding any new features, and keep the API routes and behaviour the same." (student prompt PA3-01,
 *                      verbatim in PA3/.ai_logs/pa3-session-log.md)
 * AI Contribution    : 100% AI generated / 0% human refactored (PA3 hardening of the PA2 file: C6/M4/M3/C8/T1/T2: encryption, no key logging, row lock, stock bounds, paging, safe logs)
 * Human Modifications: None
 * Verification       : mvn -B verify (PA2 API integration tests + PA3 security tests) and smoke-test.sh against docker compose
 *                      Human review: not reviewed line by line by the student (not a core auth/authorization/encryption file); verified by CI run 46583356581 (mvn -B verify 84/84, Compose smoke test 41/41)
 * Confidence         : Medium
 * ======================================================================================
 */
package edu.bu.cs763.helpdesk.service;

import edu.bu.cs763.helpdesk.crypto.FieldEncryptor;
import edu.bu.cs763.helpdesk.domain.Allocation;
import edu.bu.cs763.helpdesk.domain.AllocationStatus;
import edu.bu.cs763.helpdesk.domain.Asset;
import edu.bu.cs763.helpdesk.domain.AssetCategory;
import edu.bu.cs763.helpdesk.domain.AssetStatus;
import edu.bu.cs763.helpdesk.repository.AllocationRepository;
import edu.bu.cs763.helpdesk.repository.AssetRepository;
import edu.bu.cs763.helpdesk.security.Caller;
import edu.bu.cs763.helpdesk.support.LogSafe;
import edu.bu.cs763.helpdesk.web.dto.AssetRequest;
import jakarta.persistence.criteria.Predicate;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Asset catalog. Write operations are admin-only (enforced in SecurityConfig and on the controller).
 * PA3 changes: license key encrypted before it is stored (C6/M4) and never logged (M4); creator sub stored (C3);
 * stock bounds checked (C8); row lock on update/return (M3); search is paged (T1); log values sanitised (T2);
 * error messages are generic (M7).
 */
@Service
public class AssetService {

    private static final Logger log = LoggerFactory.getLogger(AssetService.class);
    private static final List<AllocationStatus> OUTSTANDING = List.of(AllocationStatus.ACTIVE, AllocationStatus.OVERDUE);

    private final AssetRepository assetRepository;
    private final AllocationRepository allocationRepository;
    private final FieldEncryptor encryptor;

    public AssetService(AssetRepository assetRepository, AllocationRepository allocationRepository,
                        FieldEncryptor encryptor) {
        this.assetRepository = assetRepository;
        this.allocationRepository = allocationRepository;
        this.encryptor = encryptor;
    }

    @Transactional
    public Asset create(AssetRequest request, Caller caller) {
        Asset asset = new Asset();
        apply(asset, request);
        if (asset.getTotalStock() == null) {
            asset.setTotalStock(1);
        }
        if (asset.getAvailableStock() == null) {
            asset.setAvailableStock(asset.getTotalStock());
        }
        checkStockBounds(asset);
        if (asset.getMaxCheckoutDays() == null && asset.getCategory() != null && asset.getCategory().isPhysical()) {
            asset.setMaxCheckoutDays(14);
        }
        asset.setCreatedBySub(caller.sub());
        asset.setCreatedAt(Instant.now());
        asset.setUpdatedAt(asset.getCreatedAt());
        if (asset.getStatus() == null) {
            asset.setStatus(AssetStatus.AVAILABLE);
        }
        Asset saved = assetRepository.save(asset);
        // M4: the license key is never logged.
        log.info("Asset created id={} category={} by={}", saved.getId(), saved.getCategory(), LogSafe.of(caller.sub()));
        return saved;
    }

    /** Multi-field search, one page at a time (T1). */
    @Transactional(readOnly = true)
    public List<Asset> search(AssetStatus status, AssetCategory category, String departmentProgram,
                              String courseId, String labId, String q, int page, int size) {
        Specification<Asset> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            if (category != null) {
                predicates.add(cb.equal(root.get("category"), category));
            }
            if (departmentProgram != null) {
                predicates.add(cb.equal(root.get("departmentProgram"), departmentProgram));
            }
            if (courseId != null) {
                predicates.add(cb.equal(root.get("courseId"), courseId));
            }
            if (labId != null) {
                predicates.add(cb.equal(root.get("labId"), labId));
            }
            if (q != null) {
                // name search only; the encrypted license key is never searched
                predicates.add(cb.like(cb.lower(root.get("name")), "%" + escapeLike(q.toLowerCase()) + "%", '\\'));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        return assetRepository.findAll(spec, PageRequest.of(page, size, Sort.by("createdAt", "id"))).getContent();
    }

    @Transactional(readOnly = true)
    public Asset get(UUID id) {
        return assetRepository.findById(id).orElseThrow(NotFoundException::new);
    }

    @Transactional
    public Asset update(UUID id, AssetRequest request, Caller caller) {
        Asset asset = assetRepository.findByIdForUpdate(id).orElseThrow(NotFoundException::new);
        apply(asset, request);
        checkStockBounds(asset);
        asset.setUpdatedAt(Instant.now());
        log.info("Asset updated id={} by={}", id, LogSafe.of(caller.sub()));
        return assetRepository.save(asset);
    }

    @Transactional
    public void delete(UUID id, Caller caller) {
        Asset asset = assetRepository.findByIdForUpdate(id).orElseThrow(NotFoundException::new);
        assetRepository.delete(asset);
        log.info("Asset deleted id={} by={}", id, LogSafe.of(caller.sub()));
    }

    /**
     * Returns a checked-out physical device: closes the allocation, gives the units back to the pool and records
     * the return timestamp. M3: the asset row is locked first, so two concurrent returns of the same allocation
     * cannot both add the units back.
     */
    @Transactional
    public Allocation returnAsset(UUID assetId, UUID allocationId, Caller caller) {
        Asset asset = assetRepository.findByIdForUpdate(assetId).orElseThrow(NotFoundException::new);
        if (asset.getCategory() == null || !asset.getCategory().isPhysical()) {
            throw new ConflictException("Only physical assets can be returned");
        }
        Allocation allocation;
        if (allocationId != null) {
            allocation = allocationRepository.findById(allocationId).orElseThrow(NotFoundException::new);
            if (!assetId.equals(allocation.getAssetId())) {
                throw new ConflictException("The allocation does not belong to this asset");
            }
        } else {
            allocation = allocationRepository
                    .findByAssetIdAndStatusInOrderByCheckedOutAtAsc(assetId, OUTSTANDING)
                    .stream().findFirst()
                    .orElseThrow(() -> new ConflictException("The asset has no checked-out units"));
        }
        if (allocation.getStatus() == AllocationStatus.RETURNED) {
            throw new ConflictException("The allocation has already been returned");
        }

        allocation.setStatus(AllocationStatus.RETURNED);
        allocation.setReturnedAt(Instant.now());
        allocationRepository.save(allocation);

        asset.setAvailableStock(asset.getAvailableStock() + allocation.getQuantity());
        asset.setUpdatedAt(Instant.now());
        assetRepository.save(asset);
        refreshStatus(asset);

        log.info("Asset returned assetId={} allocationId={} quantity={} by={}",
                assetId, allocation.getId(), allocation.getQuantity(), LogSafe.of(caller.sub()));
        return allocation;
    }

    /** Recalculates the asset status flag from stock and outstanding allocations. */
    @Transactional
    public void refreshStatus(Asset asset) {
        AssetStatus newStatus;
        if (allocationRepository.existsByAssetIdAndStatus(asset.getId(), AllocationStatus.OVERDUE)) {
            newStatus = AssetStatus.OVERDUE;
        } else if (asset.getCategory() == AssetCategory.CLOUD_VOUCHER) {
            boolean hasBalance = asset.getVoucherBalance() != null && asset.getVoucherBalance().signum() > 0;
            newStatus = hasBalance ? AssetStatus.AVAILABLE : AssetStatus.CHECKED_OUT;
        } else if (asset.getAvailableStock() != null && asset.getAvailableStock() <= 0) {
            newStatus = AssetStatus.CHECKED_OUT;
        } else {
            newStatus = AssetStatus.AVAILABLE;
        }
        asset.setStatus(newStatus);
        assetRepository.save(asset);
    }

    /** C8 / M1: stock can never be negative and available can never exceed total. */
    private static void checkStockBounds(Asset asset) {
        if (asset.getTotalStock() == null || asset.getTotalStock() < 0
                || asset.getAvailableStock() == null || asset.getAvailableStock() < 0
                || asset.getAvailableStock() > asset.getTotalStock()) {
            throw new BadRequestException("availableStock must be between 0 and totalStock");
        }
    }

    private static String escapeLike(String s) {
        return s.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }

    private void apply(Asset asset, AssetRequest r) {
        if (r.name() != null) {
            asset.setName(r.name());
        }
        if (r.category() != null) {
            asset.setCategory(r.category());
        }
        if (r.totalStock() != null) {
            asset.setTotalStock(r.totalStock());
        }
        if (r.availableStock() != null) {
            asset.setAvailableStock(r.availableStock());
        }
        if (r.status() != null) {
            asset.setStatus(r.status());
        }
        if (r.departmentProgram() != null) {
            asset.setDepartmentProgram(r.departmentProgram());
        }
        if (r.courseId() != null) {
            asset.setCourseId(r.courseId());
        }
        if (r.labId() != null) {
            asset.setLabId(r.labId());
        }
        if (r.voucherBalance() != null) {
            asset.setVoucherBalance(r.voucherBalance());
        }
        if (r.licenseKey() != null) {
            asset.setLicenseKeyCiphertext(encryptor.encrypt(r.licenseKey(), ResponseMapper.ASSET_LICENSE_KEY));
        }
        if (r.maxCheckoutDays() != null) {
            asset.setMaxCheckoutDays(r.maxCheckoutDays());
        }
    }
}
