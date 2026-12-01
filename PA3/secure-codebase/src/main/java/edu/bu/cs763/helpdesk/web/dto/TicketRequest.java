/*
 * ======================================================================================
 * Language / Stack   : Java 21 · Spring Boot 3.3 · Spring Security 6 (OAuth2 resource server) · Spring Data JPA · PostgreSQL 16 · Maven · Docker
 * Tool               : Claude (Anthropic), model claude-opus-5-5, Claude Code-based agentic session
 * Prompt Summary     : "You're a security engineer hardening an existing codebase. Fix the security flaws without
 *                      adding any new features, and keep the API routes and behaviour the same." (student prompt PA3-01,
 *                      verbatim in PA3/.ai_logs/pa3-session-log.md)
 * AI Contribution    : 100% AI generated / 0% human refactored (PA3 hardening of the PA2 file: C8: bounds and lengths; C3/M6: identity fields ignored)
 * Human Modifications: None
 * Verification       : mvn -B verify (PA2 API integration tests + PA3 security tests) and smoke-test.sh against docker compose
 *                      Human review: not reviewed line by line by the student (not a core auth/authorization/encryption file); verified by CI run 46583356581 (mvn -B verify 84/84, Compose smoke test 41/41)
 * Confidence         : Medium
 * ======================================================================================
 */
package edu.bu.cs763.helpdesk.web.dto;

import edu.bu.cs763.helpdesk.domain.TicketStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.List;

/**
 * Used for both creating a ticket (POST) and updating one (PUT), as in PA2.
 * On PUT, a non-null {@code status} performs the approval state transition (admin only).
 * <p>
 * C3 / M6: {@code requesterRole}, {@code reviewedBy} are still accepted so existing clients keep working, but the
 * service ignores them: the owner, the requester role and the reviewer always come from the verified token.
 */
public record TicketRequest(
        @Size(max = 200) @Pattern(regexp = Patterns.SINGLE_LINE)
        String requesterName,
        @Size(max = 50) @Pattern(regexp = Patterns.SINGLE_LINE)
        String requesterRole,
        @Pattern(regexp = Patterns.UNIT_ID)
        String courseId,
        @Pattern(regexp = Patterns.UNIT_ID)
        String labId,
        @Size(max = 200) @Pattern(regexp = Patterns.SINGLE_LINE)
        String projectName,
        @Size(max = 2000) @Pattern(regexp = Patterns.MULTI_LINE)
        String justification,
        @NotEmpty(groups = ValidationGroups.Create.class) @Size(max = 20)
        List<@Valid TicketItemRequest> items,
        TicketStatus status,
        @Size(max = 200) @Pattern(regexp = Patterns.SINGLE_LINE)
        String reviewedBy,
        @Size(max = 2000) @Pattern(regexp = Patterns.MULTI_LINE)
        String reviewNote) {
}
