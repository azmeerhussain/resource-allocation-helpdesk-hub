/*
 * ======================================================================================
 * Language / Stack   : Java 21 · Spring Boot 3.3 · Spring Security 6 (OAuth2 resource server) · Spring Data JPA · PostgreSQL 16 · Maven · Docker
 * Tool               : Claude (Anthropic), model claude-opus-5-5, Claude Code-based agentic session
 * Prompt Summary     : "You're a security engineer hardening an existing codebase. Fix the security flaws without
 *                      adding any new features, and keep the API routes and behaviour the same." (student prompt PA3-01,
 *                      verbatim in PA3/.ai_logs/pa3-session-log.md)
 * AI Contribution    : 100% AI generated / 0% human refactored (new in PA3: C6: response DTO, pool key admin-only)
 * Human Modifications: None
 * Verification       : mvn -B verify (PA2 API integration tests + PA3 security tests) and smoke-test.sh against docker compose
 *                      Human review: not reviewed line by line by the student (not a core auth/authorization/encryption file); verified by CI run 46583356581 (mvn -B verify 84/84, Compose smoke test 41/41)
 * Confidence         : Medium
 * ======================================================================================
 */
package edu.bu.cs763.helpdesk.web.dto;

import edu.bu.cs763.helpdesk.domain.AssetCategory;
import edu.bu.cs763.helpdesk.domain.AssetStatus;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Asset as returned by the API: the same JSON fields as the PA2 entity. {@code licenseKey} is the decrypted pool
 * key for admins and null for everyone else (C6: keys still in the pool are only shown to admin).
 */
public record AssetResponse(
        UUID id,
        String name,
        AssetCategory category,
        Integer totalStock,
        Integer availableStock,
        AssetStatus status,
        String departmentProgram,
        String courseId,
        String labId,
        BigDecimal voucherBalance,
        String licenseKey,
        Integer maxCheckoutDays,
        Instant createdAt,
        Instant updatedAt) {
}
