/*
 * ======================================================================================
 * Language / Stack   : Java 21 · Spring Boot 3.3 · Spring Security 6 (OAuth2 resource server) · Spring Data JPA · PostgreSQL 16 · Maven · Docker
 * Tool               : Claude (Anthropic), model claude-opus-5-5, Claude Code-based agentic session
 * Prompt Summary     : "You're a security engineer hardening an existing codebase. Fix the security flaws without
 *                      adding any new features, and keep the API routes and behaviour the same." (student prompt PA3-01,
 *                      verbatim in PA3/.ai_logs/pa3-session-log.md)
 * AI Contribution    : 100% AI generated / 0% human refactored (new in PA3: C6: response DTO, token only for allowed callers)
 * Human Modifications: None
 * Verification       : mvn -B verify (PA2 API integration tests + PA3 security tests) and smoke-test.sh against docker compose
 *                      Human review: not reviewed line by line by the student (not a core auth/authorization/encryption file); verified by CI run 46583356581 (mvn -B verify 84/84, Compose smoke test 41/41)
 * Confidence         : Medium
 * ======================================================================================
 */
package edu.bu.cs763.helpdesk.web.dto;

import edu.bu.cs763.helpdesk.domain.AllocationStatus;
import edu.bu.cs763.helpdesk.domain.AssetCategory;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Allocation as returned by the API: the same JSON fields as the PA2 entity. {@code issuedToken} is decrypted only
 * for an admin or the requester the allocation was issued to; it is null for any other caller (C6).
 */
public record AllocationResponse(
        UUID id,
        UUID ticketId,
        UUID assetId,
        String assetName,
        AssetCategory category,
        String courseId,
        String labId,
        Integer quantity,
        BigDecimal voucherAmount,
        String issuedToken,
        AllocationStatus status,
        Instant checkedOutAt,
        Instant dueAt,
        Instant returnedAt,
        Long checkoutDurationHours) {
}
