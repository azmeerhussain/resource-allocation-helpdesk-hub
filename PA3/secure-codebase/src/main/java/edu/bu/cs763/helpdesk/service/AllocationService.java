/*
 * ======================================================================================
 * Language / Stack   : Java 21 · Spring Boot 3.3 · Spring Security 6 (OAuth2 resource server) · Spring Data JPA · PostgreSQL 16 · Maven · Docker
 * Tool               : Claude (Anthropic), model claude-opus-5-5, Claude Code-based agentic session
 * Prompt Summary     : "You're a security engineer hardening an existing codebase. Fix the security flaws without
 *                      adding any new features, and keep the API routes and behaviour the same." (student prompt PA3-01,
 *                      verbatim in PA3/.ai_logs/pa3-session-log.md)
 * AI Contribution    : 100% AI generated / 0% human refactored (PA3 hardening of the PA2 file: C5: allocations filtered to linked courses/labs; M4: keys not logged)
 * Human Modifications: None
 * Verification       : mvn -B verify (PA2 API integration tests + PA3 security tests) and smoke-test.sh against docker compose
 *                      Human review: Azmeer Hussain, 2026-12-01 - reviewed visibleActive(), admin sees everything, an instructor only sees allocations they requested or that are in their courses or labs, and keys in the summary only come back for callers allowed to decrypt them
 * Confidence         : Medium
 * ======================================================================================
 */
package edu.bu.cs763.helpdesk.service;

import edu.bu.cs763.helpdesk.config.AcademicDirectory;
import edu.bu.cs763.helpdesk.domain.Allocation;
import edu.bu.cs763.helpdesk.domain.AllocationStatus;
import edu.bu.cs763.helpdesk.domain.AssetCategory;
import edu.bu.cs763.helpdesk.repository.AllocationRepository;
import edu.bu.cs763.helpdesk.repository.AssetRepository;
import edu.bu.cs763.helpdesk.security.Caller;
import edu.bu.cs763.helpdesk.web.dto.AllocationSummary;
import jakarta.persistence.criteria.Predicate;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Allocation listing and overdue tracking.
 * PA3 changes: C5 row-level filter in the database query (admin sees all; a faculty_instructor sees allocations
 * for courses/labs they are linked to in the mock directory, plus allocations issued to them); M4 keys only
 * decrypted for admin/requester and never logged.
 */
@Service
public class AllocationService {

    private static final Logger log = LoggerFactory.getLogger(AllocationService.class);

    private final AllocationRepository allocationRepository;
    private final AssetRepository assetRepository;
    private final AssetService assetService;
    private final AcademicDirectory directory;
    private final ResponseMapper mapper;

    public AllocationService(AllocationRepository allocationRepository, AssetRepository assetRepository,
                             AssetService assetService, AcademicDirectory directory, ResponseMapper mapper) {
        this.allocationRepository = allocationRepository;
        this.assetRepository = assetRepository;
        this.assetService = assetService;
        this.directory = directory;
        this.mapper = mapper;
    }

    /** Active allocations, checked-out metrics and assigned software keys the caller may see. */
    @Transactional(readOnly = true)
    public AllocationSummary activeFor(String courseId, String labId, Caller caller) {
        List<Allocation> active = allocationRepository.findAll(visibleActive(courseId, labId, caller),
                Sort.by("checkedOutAt", "id"));

        int checkedOut = active.stream()
                .filter(a -> a.getCategory() != null && a.getCategory().isPhysical())
                .mapToInt(Allocation::getQuantity).sum();
        int overdue = active.stream()
                .filter(a -> a.getStatus() == AllocationStatus.OVERDUE)
                .mapToInt(Allocation::getQuantity).sum();
        BigDecimal voucherCredit = active.stream()
                .map(Allocation::getVoucherAmount)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        List<String> keys = active.stream()
                .filter(a -> a.getCategory() == AssetCategory.SOFTWARE_LICENSE)
                .filter(a -> mapper.mayDecrypt(a, caller))
                .map(a -> mapper.issuedToken(a, caller))
                .filter(Objects::nonNull)
                .toList();

        return new AllocationSummary(courseId, labId, active.size(), checkedOut, overdue, voucherCredit, keys,
                active.stream().map(a -> mapper.allocation(a, caller)).toList());
    }

    /** C5: active/overdue allocations matching the filters AND visible to the caller. */
    private Specification<Allocation> visibleActive(String courseId, String labId, Caller caller) {
        Set<String> courses = directory.coursesFor(caller.sub());
        Set<String> labs = directory.labsFor(caller.sub());
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(root.get("status").in(AllocationStatus.ACTIVE, AllocationStatus.OVERDUE));
            if (courseId != null) {
                predicates.add(cb.equal(root.get("courseId"), courseId));
            }
            if (labId != null) {
                predicates.add(cb.equal(root.get("labId"), labId));
            }
            if (!caller.isAdmin()) {
                List<Predicate> visible = new ArrayList<>();
                visible.add(cb.equal(root.get("requesterSub"), caller.sub()));
                if (!courses.isEmpty()) {
                    visible.add(root.get("courseId").in(courses));
                }
                if (!labs.isEmpty()) {
                    visible.add(root.get("labId").in(labs));
                }
                predicates.add(cb.or(visible.toArray(new Predicate[0])));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    /** Marks physical check-outs past their due date as OVERDUE. Runs every 15 minutes. */
    @Scheduled(fixedRateString = "${helpdesk.overdue-check-ms:900000}", initialDelay = 60000)
    @Transactional
    public int markOverdue() {
        List<Allocation> late = allocationRepository.findByStatusAndDueAtBefore(AllocationStatus.ACTIVE, Instant.now());
        for (Allocation allocation : late) {
            allocation.setStatus(AllocationStatus.OVERDUE);
            allocationRepository.save(allocation);
            assetRepository.findById(allocation.getAssetId()).ifPresent(assetService::refreshStatus);
            log.warn("Allocation overdue id={} assetId={} dueAt={}",
                    allocation.getId(), allocation.getAssetId(), allocation.getDueAt());
        }
        if (!late.isEmpty()) {
            log.info("Overdue check: {} allocation(s) marked OVERDUE", late.size());
        }
        return late.size();
    }
}
