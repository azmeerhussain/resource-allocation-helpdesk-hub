/*
 * ======================================================================================
 * Language / Stack   : Java 21 · Spring Boot 3.3 · Spring Security 6 (OAuth2 resource server) · Spring Data JPA · PostgreSQL 16 · Maven · Docker
 * Tool               : Claude (Anthropic), model claude-opus-5-5, Claude Code-based agentic session
 * Prompt Summary     : "You're a security engineer hardening an existing codebase. Fix the security flaws without
 *                      adding any new features, and keep the API routes and behaviour the same." (student prompt PA3-01,
 *                      verbatim in PA3/.ai_logs/pa3-session-log.md)
 * AI Contribution    : 100% AI generated / 0% human refactored (PA3 hardening of the PA2 file: C3/C4/C5/M1/M3/M4/M5/M6/T1/T2: ownership, role and row checks, locks, unique keys, state fix, audit identity)
 * Human Modifications: None
 * Verification       : mvn -B verify (PA2 API integration tests + PA3 security tests) and smoke-test.sh against docker compose
 *                      Human review: Azmeer Hussain, 2026-12-01 - reviewed canSee(), lockVisible(), transition() and allocate(), instructors only get their own tickets and get a 404 for anyone else's, only admin can approve or allocate and never on their own ticket, rows are locked in a fixed order before stock is checked, rejecting an approved ticket now releases RESERVED, and each license allocation gets its own LIC- key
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
import edu.bu.cs763.helpdesk.domain.Ticket;
import edu.bu.cs763.helpdesk.domain.TicketEvent;
import edu.bu.cs763.helpdesk.domain.TicketItem;
import edu.bu.cs763.helpdesk.domain.TicketStatus;
import edu.bu.cs763.helpdesk.repository.AllocationRepository;
import edu.bu.cs763.helpdesk.repository.AssetRepository;
import edu.bu.cs763.helpdesk.repository.TicketEventRepository;
import edu.bu.cs763.helpdesk.repository.TicketRepository;
import edu.bu.cs763.helpdesk.security.Caller;
import edu.bu.cs763.helpdesk.security.Roles;
import edu.bu.cs763.helpdesk.support.LogSafe;
import edu.bu.cs763.helpdesk.web.dto.TicketDetails;
import edu.bu.cs763.helpdesk.web.dto.TicketItemRequest;
import edu.bu.cs763.helpdesk.web.dto.TicketRequest;
import jakarta.persistence.criteria.Predicate;
import java.math.BigDecimal;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Help desk tickets and the allocation engine.
 * <ul>
 *   <li>C3: the owner is the token's sub ({@code requester_sub}), stored on create; reviewer, allocator and audit
 *       actor are the token's sub (M6). Body fields {@code requesterRole}, {@code reviewedBy},
 *       {@code allocatedBy} are ignored.</li>
 *   <li>C5: a faculty_instructor only sees/changes their own tickets; anything else is 404. Admin sees all.</li>
 *   <li>C4: only admin changes status (approve/reject/close) and allocates, never on their own ticket.
 *       Only the owner edits or deletes, and only while PENDING.</li>
 *   <li>M1: quantity / voucher amount must be positive (also validated in the DTOs and by DB CHECKs).</li>
 *   <li>M3: ticket and asset rows are locked (SELECT ... FOR UPDATE) before check-then-deduct; assets in a fixed
 *       order so two allocations cannot deadlock.</li>
 *   <li>M4: each allocation gets its own random key/token, stored encrypted and never logged.</li>
 *   <li>M5: APPROVED -&gt; REJECTED releases the RESERVED flag on the ticket's assets.</li>
 *   <li>M6: deleting a ticket keeps its audit history and adds a DELETED event.</li>
 * </ul>
 */
@Service
public class TicketService {

    private static final Logger log = LoggerFactory.getLogger(TicketService.class);
    private static final SecureRandom RANDOM = new SecureRandom();

    /** Allowed review transitions through PUT. ALLOCATED is only reachable through /allocate. */
    private static final Map<TicketStatus, Set<TicketStatus>> TRANSITIONS = Map.of(
            TicketStatus.PENDING, Set.of(TicketStatus.APPROVED, TicketStatus.REJECTED),
            TicketStatus.APPROVED, Set.of(TicketStatus.REJECTED),
            TicketStatus.REJECTED, Set.of(TicketStatus.CLOSED),
            TicketStatus.ALLOCATED, Set.of(TicketStatus.CLOSED),
            TicketStatus.CLOSED, Set.of());

    private final TicketRepository ticketRepository;
    private final TicketEventRepository eventRepository;
    private final AssetRepository assetRepository;
    private final AllocationRepository allocationRepository;
    private final AssetService assetService;
    private final FieldEncryptor encryptor;
    private final ResponseMapper mapper;

    public TicketService(TicketRepository ticketRepository, TicketEventRepository eventRepository,
                         AssetRepository assetRepository, AllocationRepository allocationRepository,
                         AssetService assetService, FieldEncryptor encryptor, ResponseMapper mapper) {
        this.ticketRepository = ticketRepository;
        this.eventRepository = eventRepository;
        this.assetRepository = assetRepository;
        this.allocationRepository = allocationRepository;
        this.assetService = assetService;
        this.encryptor = encryptor;
        this.mapper = mapper;
    }

    @Transactional
    public Ticket create(TicketRequest request, Caller caller) {
        if (!caller.isFaculty()) {
            throw new AccessDeniedException("Only faculty_instructor can submit tickets");
        }
        Ticket ticket = new Ticket();
        ticket.setRequesterSub(caller.sub());
        ticket.setRequesterName(request.requesterName() != null ? request.requesterName() : caller.sub());
        ticket.setRequesterRole(Roles.FACULTY);
        ticket.setCourseId(request.courseId());
        ticket.setLabId(request.labId());
        ticket.setProjectName(request.projectName());
        ticket.setJustification(request.justification());
        ticket.setStatus(TicketStatus.PENDING);
        ticket.setCreatedAt(Instant.now());
        ticket.setUpdatedAt(ticket.getCreatedAt());
        addItems(ticket, request.items());

        Ticket saved = ticketRepository.save(ticket);
        recordEvent(saved.getId(), null, TicketStatus.PENDING.name(), caller.sub(), "Ticket submitted");
        log.info("Ticket submitted id={} requester={} items={}",
                saved.getId(), LogSafe.of(caller.sub()), saved.getItems().size());
        return saved;
    }

    /** C5: admin sees every ticket; anyone else only the tickets they own. Paged (T1). */
    @Transactional(readOnly = true)
    public List<Ticket> search(TicketStatus status, String courseId, String labId, String projectName,
                               UUID assetId, Caller caller, int page, int size) {
        Specification<Ticket> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (!caller.isAdmin()) {
                predicates.add(cb.equal(root.get("requesterSub"), caller.sub()));
            }
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            if (courseId != null) {
                predicates.add(cb.equal(root.get("courseId"), courseId));
            }
            if (labId != null) {
                predicates.add(cb.equal(root.get("labId"), labId));
            }
            if (projectName != null) {
                predicates.add(cb.equal(root.get("projectName"), projectName));
            }
            if (assetId != null) {
                query.distinct(true);
                predicates.add(cb.equal(root.join("items").get("assetId"), assetId));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        return ticketRepository.findAll(spec, PageRequest.of(page, size, Sort.by("createdAt", "id"))).getContent();
    }

    @Transactional(readOnly = true)
    public TicketDetails details(UUID id, Caller caller) {
        Ticket ticket = ticketRepository.findById(id).filter(t -> canSee(t, caller)).orElseThrow(NotFoundException::new);
        List<TicketEvent> history = eventRepository.findByTicketIdOrderByOccurredAtAsc(id);
        List<Allocation> allocations = allocationRepository.findByTicketId(id);

        int totalQuantity = ticket.getItems().stream()
                .map(TicketItem::getQuantity).filter(Objects::nonNull).mapToInt(Integer::intValue).sum();
        BigDecimal totalVoucher = ticket.getItems().stream()
                .map(TicketItem::getVoucherAmount).filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        Instant end = ticket.getStatus() == TicketStatus.CLOSED ? ticket.getUpdatedAt() : Instant.now();
        long hoursOpen = Duration.between(ticket.getCreatedAt(), end).toHours();

        TicketDetails.Metrics metrics = new TicketDetails.Metrics(
                ticket.getItems().size(), totalQuantity, totalVoucher, hoursOpen, history.size());
        return new TicketDetails(mapper.ticket(ticket), history,
                allocations.stream().map(a -> mapper.allocation(a, caller)).toList(), metrics);
    }

    /**
     * PUT handler. If the body carries a status different from the current one, this is the review / approval
     * transition (admin only, never on the admin's own ticket). Otherwise the owner edits the ticket contents
     * (PENDING only).
     */
    @Transactional
    public Ticket update(UUID id, TicketRequest request, Caller caller) {
        Ticket ticket = lockVisible(id, caller);
        if (request.status() != null && request.status() != ticket.getStatus()) {
            return transition(ticket, request, caller);
        }
        if (!caller.is(ticket.getRequesterSub())) {
            throw new AccessDeniedException("Only the requester can edit a ticket");
        }
        if (ticket.getStatus() != TicketStatus.PENDING) {
            throw new ConflictException("Only PENDING tickets can be edited");
        }
        if (request.requesterName() != null) {
            ticket.setRequesterName(request.requesterName());
        }
        if (request.courseId() != null) {
            ticket.setCourseId(request.courseId());
        }
        if (request.labId() != null) {
            ticket.setLabId(request.labId());
        }
        if (request.projectName() != null) {
            ticket.setProjectName(request.projectName());
        }
        if (request.justification() != null) {
            ticket.setJustification(request.justification());
        }
        if (request.items() != null) {
            if (request.items().isEmpty()) {
                throw new BadRequestException("A ticket needs at least one item");
            }
            ticket.getItems().clear();
            addItems(ticket, request.items());
        }
        ticket.setUpdatedAt(Instant.now());
        Ticket saved = ticketRepository.save(ticket);
        recordEvent(id, TicketStatus.PENDING.name(), TicketStatus.PENDING.name(), caller.sub(), "Ticket contents updated");
        log.info("Ticket updated id={} by={}", id, LogSafe.of(caller.sub()));
        return saved;
    }

    private Ticket transition(Ticket ticket, TicketRequest request, Caller caller) {
        if (!caller.isAdmin()) {
            throw new AccessDeniedException("Only admin can change a ticket's status");
        }
        if (caller.is(ticket.getRequesterSub())) {
            throw new AccessDeniedException("An admin cannot review their own ticket");
        }
        TicketStatus from = ticket.getStatus();
        TicketStatus to = request.status();
        if (!TRANSITIONS.getOrDefault(from, Set.of()).contains(to)) {
            throw new ConflictException("Invalid ticket status transition"
                    + (to == TicketStatus.ALLOCATED ? " (use POST /allocate)" : ""));
        }
        ticket.setStatus(to);
        ticket.setReviewedBy(caller.sub());
        ticket.setReviewNote(request.reviewNote());
        ticket.setReviewedAt(Instant.now());
        ticket.setUpdatedAt(Instant.now());
        Ticket saved = ticketRepository.save(ticket);

        if (to == TicketStatus.APPROVED) {
            // Approval only flags the requested physical assets as RESERVED; inventory is untouched
            // until the separate /allocate command runs.
            for (TicketItem item : ticket.getItems()) {
                assetRepository.findByIdForUpdate(item.getAssetId()).ifPresent(asset -> {
                    if (asset.getCategory() != null && asset.getCategory().isPhysical()
                            && asset.getStatus() == AssetStatus.AVAILABLE) {
                        asset.setStatus(AssetStatus.RESERVED);
                        assetRepository.save(asset);
                    }
                });
            }
        } else if (from == TicketStatus.APPROVED && to == TicketStatus.REJECTED) {
            releaseReservations(ticket);
        }
        recordEvent(ticket.getId(), from.name(), to.name(), caller.sub(), request.reviewNote());
        log.info("Ticket transition id={} {} -> {} by={}", ticket.getId(), from, to, LogSafe.of(caller.sub()));
        return saved;
    }

    /** M5: put RESERVED assets back to their real status unless another APPROVED ticket still holds them. */
    private void releaseReservations(Ticket ticket) {
        ticket.getItems().stream().map(TicketItem::getAssetId).distinct().sorted().forEach(assetId ->
                assetRepository.findByIdForUpdate(assetId).ifPresent(asset -> {
                    if (asset.getStatus() == AssetStatus.RESERVED
                            && !ticketRepository.existsOtherWithStatusAndAsset(TicketStatus.APPROVED, assetId,
                                    ticket.getId())) {
                        assetService.refreshStatus(asset);
                    }
                }));
    }

    @Transactional
    public void delete(UUID id, Caller caller) {
        Ticket ticket = lockVisible(id, caller);
        if (!caller.is(ticket.getRequesterSub())) {
            throw new AccessDeniedException("Only the requester can delete a ticket");
        }
        if (ticket.getStatus() != TicketStatus.PENDING) {
            throw new ConflictException("Only PENDING tickets can be deleted");
        }
        // M6: the history is kept (no deleteByTicketId); the deletion itself is recorded.
        recordEvent(id, ticket.getStatus().name(), "DELETED", caller.sub(), "Ticket deleted by requester");
        ticketRepository.delete(ticket);
        log.info("Ticket deleted id={} by={}", id, LogSafe.of(caller.sub()));
    }

    /**
     * Allocation execution command: processes an APPROVED ticket, deducts inventory atomically (all items or
     * none) and issues license keys / voucher codes / hardware assignment tokens.
     */
    @Transactional
    public List<Allocation> allocate(UUID id, Caller caller) {
        if (!caller.isAdmin()) {
            throw new AccessDeniedException("Only admin can allocate");
        }
        Ticket ticket = ticketRepository.findByIdForUpdate(id).orElseThrow(NotFoundException::new);
        if (caller.is(ticket.getRequesterSub())) {
            throw new AccessDeniedException("An admin cannot allocate their own ticket");
        }
        if (ticket.getStatus() != TicketStatus.APPROVED) {
            throw new ConflictException("Only APPROVED tickets can be allocated");
        }

        // M3: lock every asset row in a fixed (sorted) order before any check, so concurrent allocations
        // serialise on the same rows and cannot deadlock.
        Map<UUID, Asset> assets = new TreeMap<>();
        ticket.getItems().stream().map(TicketItem::getAssetId).distinct().sorted().forEach(assetId ->
                assets.put(assetId, assetRepository.findByIdForUpdate(assetId).orElseThrow(NotFoundException::new)));

        List<Allocation> created = new ArrayList<>();
        Instant now = Instant.now();

        for (TicketItem item : ticket.getItems()) {
            Asset asset = assets.get(item.getAssetId());
            int quantity = item.getQuantity() == null ? 1 : item.getQuantity();
            if (quantity <= 0) { // M1 defence in depth (the DTO and the DB already reject this)
                throw new ConflictException("Requested quantity must be greater than zero");
            }

            Allocation allocation = new Allocation();
            allocation.setTicketId(ticket.getId());
            allocation.setAssetId(asset.getId());
            allocation.setRequesterSub(ticket.getRequesterSub());
            allocation.setAssetName(asset.getName());
            allocation.setCategory(asset.getCategory());
            allocation.setCourseId(ticket.getCourseId());
            allocation.setLabId(ticket.getLabId());
            allocation.setQuantity(quantity);
            allocation.setStatus(AllocationStatus.ACTIVE);
            allocation.setCheckedOutAt(now);

            String issued;
            if (asset.getCategory() == AssetCategory.CLOUD_VOUCHER) {
                BigDecimal amount = item.getVoucherAmount();
                if (amount == null || amount.signum() <= 0) { // M1
                    throw new ConflictException("Voucher items need a voucher amount greater than zero");
                }
                BigDecimal balance = asset.getVoucherBalance() == null ? BigDecimal.ZERO : asset.getVoucherBalance();
                BigDecimal remaining = balance.subtract(amount);
                if (remaining.signum() < 0) {
                    log.info("Allocation refused ticketId={} assetId={} reason=insufficient-voucher-balance",
                            ticket.getId(), asset.getId());
                    throw new ConflictException("Insufficient voucher balance for the requested item");
                }
                asset.setVoucherBalance(remaining);
                allocation.setVoucherAmount(amount);
                issued = "VCH-" + randomToken(6);
            } else {
                int available = asset.getAvailableStock() == null ? 0 : asset.getAvailableStock();
                if (available < quantity) {
                    log.info("Allocation refused ticketId={} assetId={} reason=insufficient-stock",
                            ticket.getId(), asset.getId());
                    throw new ConflictException("Insufficient stock for the requested item");
                }
                asset.setAvailableStock(available - quantity);
                if (asset.getCategory() == AssetCategory.SOFTWARE_LICENSE) {
                    // M4: a unique seat key per allocation instead of handing out the shared pool key
                    issued = "LIC-" + randomToken(8);
                } else {
                    issued = "HW-" + randomToken(6);
                    int days = asset.getMaxCheckoutDays() == null ? 14 : asset.getMaxCheckoutDays();
                    allocation.setDueAt(now.plus(days, ChronoUnit.DAYS));
                }
            }
            allocation.setIssuedTokenCiphertext(encryptor.encrypt(issued, ResponseMapper.ALLOCATION_ISSUED_TOKEN));
            asset.setUpdatedAt(now);
            assetRepository.save(asset);
            Allocation saved = allocationRepository.save(allocation);
            assetService.refreshStatus(asset);
            created.add(saved);
            // M4: the issued key/token is never logged
            log.info("Allocated ticketId={} assetId={} category={} quantity={}",
                    ticket.getId(), asset.getId(), asset.getCategory(), quantity);
        }

        ticket.setStatus(TicketStatus.ALLOCATED);
        ticket.setAllocatedBy(caller.sub());
        ticket.setAllocatedAt(now);
        ticket.setUpdatedAt(now);
        ticketRepository.save(ticket);
        recordEvent(ticket.getId(), TicketStatus.APPROVED.name(), TicketStatus.ALLOCATED.name(), caller.sub(),
                created.size() + " allocation(s) executed");
        log.info("Ticket allocated id={} allocations={} by={}", ticket.getId(), created.size(), LogSafe.of(caller.sub()));
        return created;
    }

    /** C5: admin can see any ticket; anyone else only their own. */
    private static boolean canSee(Ticket ticket, Caller caller) {
        return caller.isAdmin() || caller.is(ticket.getRequesterSub());
    }

    /** Locks the ticket row and returns it, or 404 if it does not exist or the caller may not see it (C5). */
    private Ticket lockVisible(UUID id, Caller caller) {
        return ticketRepository.findByIdForUpdate(id).filter(t -> canSee(t, caller)).orElseThrow(NotFoundException::new);
    }

    private void addItems(Ticket ticket, List<TicketItemRequest> items) {
        if (items == null) {
            return;
        }
        for (TicketItemRequest r : items) {
            TicketItem item = new TicketItem();
            item.setAssetId(r.assetId());
            item.setQuantity(r.quantity() == null ? 1 : r.quantity());
            item.setVoucherAmount(r.voucherAmount());
            ticket.addItem(item);
        }
    }

    private void recordEvent(UUID ticketId, String from, String to, String actor, String note) {
        TicketEvent event = new TicketEvent();
        event.setTicketId(ticketId);
        event.setFromStatus(from);
        event.setToStatus(to);
        event.setActor(actor);
        event.setNote(note);
        event.setOccurredAt(Instant.now());
        eventRepository.save(event);
    }

    /** Random upper-case hex from a CSPRNG ({@code bytes * 2} characters). */
    private static String randomToken(int bytes) {
        byte[] b = new byte[bytes];
        RANDOM.nextBytes(b);
        return HexFormat.of().withUpperCase().formatHex(b);
    }
}
