/*
 * ======================================================================================
 * Language / Stack   : Java 21 · Spring Boot 3.3 · Spring Security 6 (OAuth2 resource server) · Spring Data JPA · PostgreSQL 16 · Maven · Docker
 * Tool               : Claude (Anthropic), model claude-opus-5-5, Claude Code-based agentic session
 * Prompt Summary     : "You're a security engineer hardening an existing codebase. Fix the security flaws without
 *                      adding any new features, and keep the API routes and behaviour the same." (student prompt PA3-01,
 *                      verbatim in PA3/.ai_logs/pa3-session-log.md)
 * AI Contribution    : 100% AI generated / 0% human refactored (new in PA3: C6: the only place the sensitive field is decrypted, for allowed callers only)
 * Human Modifications: None
 * Verification       : mvn -B verify (PA2 API integration tests + PA3 security tests) and smoke-test.sh against docker compose
 *                      Human review: Azmeer Hussain, 2026-12-01 - reviewed asset() and issuedToken(), this is the only place keys get decrypted, asset keys only go to admin, and allocation keys only go to admin or that allocation's requester, everyone else gets null
 * Confidence         : Medium
 * ======================================================================================
 */
package edu.bu.cs763.helpdesk.service;

import edu.bu.cs763.helpdesk.crypto.FieldEncryptor;
import edu.bu.cs763.helpdesk.domain.Allocation;
import edu.bu.cs763.helpdesk.domain.Asset;
import edu.bu.cs763.helpdesk.domain.Ticket;
import edu.bu.cs763.helpdesk.security.Caller;
import edu.bu.cs763.helpdesk.web.dto.AllocationResponse;
import edu.bu.cs763.helpdesk.web.dto.AssetResponse;
import edu.bu.cs763.helpdesk.web.dto.TicketResponse;
import org.springframework.stereotype.Component;

/**
 * Builds API responses from entities. This is the only place the sensitive field is decrypted (C6), and only
 * for callers who may see it:
 * <ul>
 *   <li>Asset license key (a key still in the pool): admin only.</li>
 *   <li>Allocation issued key/token: admin, or the requester the allocation was issued to.</li>
 * </ul>
 * Everyone else gets {@code null} in that field; the ciphertext is never returned.
 */
@Component
public class ResponseMapper {

    public static final String ASSET_LICENSE_KEY = "asset.license_key";
    public static final String ALLOCATION_ISSUED_TOKEN = "allocation.issued_token";

    private final FieldEncryptor encryptor;

    public ResponseMapper(FieldEncryptor encryptor) {
        this.encryptor = encryptor;
    }

    public AssetResponse asset(Asset a, Caller caller) {
        String licenseKey = caller.isAdmin() ? encryptor.decrypt(a.getLicenseKeyCiphertext(), ASSET_LICENSE_KEY) : null;
        return new AssetResponse(a.getId(), a.getName(), a.getCategory(), a.getTotalStock(), a.getAvailableStock(),
                a.getStatus(), a.getDepartmentProgram(), a.getCourseId(), a.getLabId(), a.getVoucherBalance(),
                licenseKey, a.getMaxCheckoutDays(), a.getCreatedAt(), a.getUpdatedAt());
    }

    public boolean mayDecrypt(Allocation a, Caller caller) {
        return caller.isAdmin() || caller.is(a.getRequesterSub());
    }

    public String issuedToken(Allocation a, Caller caller) {
        return mayDecrypt(a, caller) ? encryptor.decrypt(a.getIssuedTokenCiphertext(), ALLOCATION_ISSUED_TOKEN) : null;
    }

    public AllocationResponse allocation(Allocation a, Caller caller) {
        return new AllocationResponse(a.getId(), a.getTicketId(), a.getAssetId(), a.getAssetName(), a.getCategory(),
                a.getCourseId(), a.getLabId(), a.getQuantity(), a.getVoucherAmount(), issuedToken(a, caller),
                a.getStatus(), a.getCheckedOutAt(), a.getDueAt(), a.getReturnedAt(), a.getCheckoutDurationHours());
    }

    public TicketResponse ticket(Ticket t) {
        return new TicketResponse(t.getId(), t.getRequesterName(), t.getRequesterRole(), t.getCourseId(),
                t.getLabId(), t.getProjectName(), t.getJustification(), t.getStatus(), t.getReviewedBy(),
                t.getReviewNote(), t.getReviewedAt(), t.getAllocatedBy(), t.getAllocatedAt(), t.getCreatedAt(),
                t.getUpdatedAt(), t.getItems().stream()
                        .map(i -> new TicketResponse.Item(i.getId(), i.getAssetId(), i.getQuantity(), i.getVoucherAmount()))
                        .toList());
    }
}
