/*
 * ======================================================================================
 * Language / Stack   : Java 21 · Spring Boot 3.3 · Spring Security 6 (OAuth2 resource server) · Spring Data JPA · PostgreSQL 16 · Maven · Docker
 * Tool               : Claude (Anthropic), model claude-opus-5-5, Claude Code-based agentic session
 * Prompt Summary     : "You're a security engineer hardening an existing codebase. Fix the security flaws without
 *                      adding any new features, and keep the API routes and behaviour the same." (student prompt PA3-01,
 *                      verbatim in PA3/.ai_logs/pa3-session-log.md)
 * AI Contribution    : 100% AI generated / 0% human refactored (PA3 hardening of the PA2 file: C3/C4/C8/T1: token identity, @PreAuthorize, validation, paging)
 * Human Modifications: None
 * Verification       : mvn -B verify (PA2 API integration tests + PA3 security tests) and smoke-test.sh against docker compose
 *                      Human review: not reviewed line by line by the student (not a core auth/authorization/encryption file); verified by CI run 46583356581 (mvn -B verify 84/84, Compose smoke test 41/41)
 * Confidence         : Medium
 * ======================================================================================
 */
package edu.bu.cs763.helpdesk.web;

import edu.bu.cs763.helpdesk.domain.TicketStatus;
import edu.bu.cs763.helpdesk.security.Caller;
import edu.bu.cs763.helpdesk.service.ResponseMapper;
import edu.bu.cs763.helpdesk.service.TicketService;
import edu.bu.cs763.helpdesk.web.dto.AllocateRequest;
import edu.bu.cs763.helpdesk.web.dto.AllocationResponse;
import edu.bu.cs763.helpdesk.web.dto.Patterns;
import edu.bu.cs763.helpdesk.web.dto.TicketDetails;
import edu.bu.cs763.helpdesk.web.dto.TicketRequest;
import edu.bu.cs763.helpdesk.web.dto.TicketResponse;
import edu.bu.cs763.helpdesk.web.dto.ValidationGroups;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import jakarta.validation.groups.Default;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Same routes and JSON as PA2. PA3: explicit role rule per method (C4), validated input (C8), the caller identity
 * comes from the token (C3) and row-level checks happen in {@link TicketService} (C5).
 */
@RestController
@Validated
@RequestMapping("/api/v1/assets/tickets")
public class TicketController {

    static final String FACULTY = "hasRole('faculty_instructor')";
    static final String ADMIN = "hasRole('admin')";
    static final String ANY_ROLE = "hasAnyRole('admin','faculty_instructor')";

    private final TicketService ticketService;
    private final ResponseMapper mapper;

    public TicketController(TicketService ticketService, ResponseMapper mapper) {
        this.ticketService = ticketService;
        this.mapper = mapper;
    }

    @PostMapping
    @PreAuthorize(FACULTY)
    public ResponseEntity<TicketResponse> create(
            @Validated({Default.class, ValidationGroups.Create.class}) @RequestBody TicketRequest request,
            Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(mapper.ticket(ticketService.create(request, Caller.of(authentication))));
    }

    @GetMapping
    @PreAuthorize(ANY_ROLE)
    public List<TicketResponse> search(@RequestParam(required = false) TicketStatus status,
                                       @RequestParam(required = false) @Pattern(regexp = Patterns.UNIT_ID) String courseId,
                                       @RequestParam(required = false) @Pattern(regexp = Patterns.UNIT_ID) String labId,
                                       @RequestParam(required = false) @Size(max = 200) String projectName,
                                       @RequestParam(required = false) UUID assetId,
                                       @RequestParam(defaultValue = "0") @Min(0) @Max(10_000) int page,
                                       @RequestParam(defaultValue = "100") @Min(1) @Max(100) int size,
                                       Authentication authentication) {
        return ticketService.search(status, courseId, labId, projectName, assetId, Caller.of(authentication), page, size)
                .stream().map(mapper::ticket).toList();
    }

    @GetMapping("/{ticketId}")
    @PreAuthorize(ANY_ROLE)
    public TicketDetails get(@PathVariable UUID ticketId, Authentication authentication) {
        return ticketService.details(ticketId, Caller.of(authentication));
    }

    @PutMapping("/{ticketId}")
    @PreAuthorize(ANY_ROLE)
    public TicketResponse update(@PathVariable UUID ticketId, @Valid @RequestBody TicketRequest request,
                                 Authentication authentication) {
        return mapper.ticket(ticketService.update(ticketId, request, Caller.of(authentication)));
    }

    @DeleteMapping("/{ticketId}")
    @PreAuthorize(FACULTY)
    public ResponseEntity<Void> delete(@PathVariable UUID ticketId, Authentication authentication) {
        ticketService.delete(ticketId, Caller.of(authentication));
        return ResponseEntity.noContent().build();
    }

    /** {@code allocatedBy} in the optional body is validated but ignored: the allocator is the token's sub (M6). */
    @PostMapping("/{ticketId}/allocate")
    @PreAuthorize(ADMIN)
    public ResponseEntity<List<AllocationResponse>> allocate(@PathVariable UUID ticketId,
                                                             @Valid @RequestBody(required = false) AllocateRequest request,
                                                             Authentication authentication) {
        Caller caller = Caller.of(authentication);
        List<AllocationResponse> allocations = ticketService.allocate(ticketId, caller).stream()
                .map(a -> mapper.allocation(a, caller)).toList();
        return ResponseEntity.status(HttpStatus.CREATED).body(allocations);
    }
}
