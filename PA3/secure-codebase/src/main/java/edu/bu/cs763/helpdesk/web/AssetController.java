/*
 * ======================================================================================
 * Language / Stack   : Java 21 · Spring Boot 3.3 · Spring Security 6 (OAuth2 resource server) · Spring Data JPA · PostgreSQL 16 · Maven · Docker
 * Tool               : Claude (Anthropic), model claude-opus-5-5, Claude Code-based agentic session
 * Prompt Summary     : "You're a security engineer hardening an existing codebase. Fix the security flaws without
 *                      adding any new features, and keep the API routes and behaviour the same." (student prompt PA3-01,
 *                      verbatim in PA3/.ai_logs/pa3-session-log.md)
 * AI Contribution    : 100% AI generated / 0% human refactored (PA3 hardening of the PA2 file: C4/C8/C6/T1: @PreAuthorize, validation, response DTOs, paging)
 * Human Modifications: None
 * Verification       : mvn -B verify (PA2 API integration tests + PA3 security tests) and smoke-test.sh against docker compose
 *                      Human review: not reviewed line by line by the student (not a core auth/authorization/encryption file); verified by CI run 46583356581 (mvn -B verify 84/84, Compose smoke test 41/41)
 * Confidence         : Medium
 * ======================================================================================
 */
package edu.bu.cs763.helpdesk.web;

import edu.bu.cs763.helpdesk.domain.AssetCategory;
import edu.bu.cs763.helpdesk.domain.AssetStatus;
import edu.bu.cs763.helpdesk.security.Caller;
import edu.bu.cs763.helpdesk.service.AllocationService;
import edu.bu.cs763.helpdesk.service.AssetService;
import edu.bu.cs763.helpdesk.service.ResponseMapper;
import edu.bu.cs763.helpdesk.web.dto.AllocationResponse;
import edu.bu.cs763.helpdesk.web.dto.AllocationSummary;
import edu.bu.cs763.helpdesk.web.dto.AssetRequest;
import edu.bu.cs763.helpdesk.web.dto.AssetResponse;
import edu.bu.cs763.helpdesk.web.dto.Patterns;
import edu.bu.cs763.helpdesk.web.dto.ReturnRequest;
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
 * Same routes and JSON as PA2. PA3: every method has an explicit role rule (C4, repeated from SecurityConfig),
 * request bodies and query parameters are validated (C8), and responses go through {@link ResponseMapper} so the
 * license key is only decrypted for admins (C6).
 */
@RestController
@Validated
@RequestMapping("/api/v1/assets")
public class AssetController {

    static final String ADMIN = "hasRole('admin')";
    static final String ANY_ROLE = "hasAnyRole('admin','faculty_instructor')";

    private final AssetService assetService;
    private final AllocationService allocationService;
    private final ResponseMapper mapper;

    public AssetController(AssetService assetService, AllocationService allocationService, ResponseMapper mapper) {
        this.assetService = assetService;
        this.allocationService = allocationService;
        this.mapper = mapper;
    }

    @PostMapping
    @PreAuthorize(ADMIN)
    public ResponseEntity<AssetResponse> create(
            @Validated({Default.class, ValidationGroups.Create.class}) @RequestBody AssetRequest request,
            Authentication authentication) {
        Caller caller = Caller.of(authentication);
        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.asset(assetService.create(request, caller), caller));
    }

    /** Any logged-in user can search the catalog. Paged with optional page / size (T1). */
    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public List<AssetResponse> search(@RequestParam(required = false) AssetStatus status,
                                      @RequestParam(required = false) AssetCategory category,
                                      @RequestParam(required = false) @Pattern(regexp = Patterns.UNIT_ID) String departmentProgram,
                                      @RequestParam(required = false) @Pattern(regexp = Patterns.UNIT_ID) String courseId,
                                      @RequestParam(required = false) @Pattern(regexp = Patterns.UNIT_ID) String labId,
                                      @RequestParam(required = false) @Size(max = 100) String q,
                                      @RequestParam(defaultValue = "0") @Min(0) @Max(10_000) int page,
                                      @RequestParam(defaultValue = "100") @Min(1) @Max(100) int size,
                                      Authentication authentication) {
        Caller caller = Caller.of(authentication);
        return assetService.search(status, category, departmentProgram, courseId, labId, q, page, size).stream()
                .map(a -> mapper.asset(a, caller)).toList();
    }

    @GetMapping("/allocations")
    @PreAuthorize(ANY_ROLE)
    public AllocationSummary allocations(
            @RequestParam(required = false) @Pattern(regexp = Patterns.UNIT_ID) String courseId,
            @RequestParam(required = false) @Pattern(regexp = Patterns.UNIT_ID) String labId,
            Authentication authentication) {
        return allocationService.activeFor(courseId, labId, Caller.of(authentication));
    }

    @GetMapping("/{assetId}")
    @PreAuthorize("isAuthenticated()")
    public AssetResponse get(@PathVariable UUID assetId, Authentication authentication) {
        return mapper.asset(assetService.get(assetId), Caller.of(authentication));
    }

    @PutMapping("/{assetId}")
    @PreAuthorize(ADMIN)
    public AssetResponse update(@PathVariable UUID assetId, @Valid @RequestBody AssetRequest request,
                                Authentication authentication) {
        Caller caller = Caller.of(authentication);
        return mapper.asset(assetService.update(assetId, request, caller), caller);
    }

    @DeleteMapping("/{assetId}")
    @PreAuthorize(ADMIN)
    public ResponseEntity<Void> delete(@PathVariable UUID assetId, Authentication authentication) {
        assetService.delete(assetId, Caller.of(authentication));
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{assetId}/return")
    @PreAuthorize(ADMIN)
    public AllocationResponse returnAsset(@PathVariable UUID assetId,
                                          @Valid @RequestBody(required = false) ReturnRequest request,
                                          Authentication authentication) {
        Caller caller = Caller.of(authentication);
        return mapper.allocation(
                assetService.returnAsset(assetId, request == null ? null : request.allocationId(), caller), caller);
    }
}
