/*
 * ======================================================================================
 * Language / Stack   : Java 21 · Spring Boot 3.3 · Spring Security 6 (OAuth2 resource server) · Spring Data JPA · PostgreSQL 16 · Maven · Docker
 * Tool               : Claude (Anthropic), model claude-opus-5-5, Claude Code-based agentic session
 * Prompt Summary     : "You're a security engineer hardening an existing codebase. Fix the security flaws without
 *                      adding any new features, and keep the API routes and behaviour the same." (student prompt PA3-01,
 *                      verbatim in PA3/.ai_logs/pa3-session-log.md)
 * AI Contribution    : 100% AI generated / 0% human refactored (PA3 hardening of the PA2 file: C8: bounds, lengths, allowed values)
 * Human Modifications: None
 * Verification       : mvn -B verify (PA2 API integration tests + PA3 security tests) and smoke-test.sh against docker compose
 *                      Human review: not reviewed line by line by the student (not a core auth/authorization/encryption file); verified by CI run 46583356581 (mvn -B verify 84/84, Compose smoke test 41/41)
 * Confidence         : Medium
 * ======================================================================================
 */
package edu.bu.cs763.helpdesk.web.dto;

import edu.bu.cs763.helpdesk.domain.AssetCategory;
import edu.bu.cs763.helpdesk.domain.AssetStatus;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

/**
 * Body of POST and PUT /api/v1/assets[/{id}] (admin only). Same fields as PA2; C8 adds bounds, lengths and
 * allowed values. Unknown fields are rejected globally (spring.jackson.deserialization.fail-on-unknown-properties).
 * Enum fields only accept their listed values. availableStock &lt;= totalStock is checked in AssetService.
 */
public record AssetRequest(
        @NotBlank(groups = ValidationGroups.Create.class) @Size(max = 200) @Pattern(regexp = Patterns.SINGLE_LINE)
        String name,
        @NotNull(groups = ValidationGroups.Create.class)
        AssetCategory category,
        @Min(0) @Max(100_000)
        Integer totalStock,
        @Min(0) @Max(100_000)
        Integer availableStock,
        AssetStatus status,
        @Pattern(regexp = Patterns.UNIT_ID)
        String departmentProgram,
        @Pattern(regexp = Patterns.UNIT_ID)
        String courseId,
        @Pattern(regexp = Patterns.UNIT_ID)
        String labId,
        @DecimalMin("0.00") @DecimalMax("10000000.00") @Digits(integer = 10, fraction = 2)
        BigDecimal voucherBalance,
        @Pattern(regexp = Patterns.LICENSE_KEY)
        String licenseKey,
        @Min(1) @Max(365)
        Integer maxCheckoutDays) {
}
