/*
 * ======================================================================================
 * Language / Stack   : Java 21 · Spring Boot 3.3 · Spring Security 6 (OAuth2 resource server) · Spring Data JPA · PostgreSQL 16 · Maven · Docker
 * Tool               : Claude (Anthropic), model claude-opus-5-5, Claude Code-based agentic session
 * Prompt Summary     : "You're a security engineer hardening an existing codebase. Fix the security flaws without
 *                      adding any new features, and keep the API routes and behaviour the same." (student prompt PA3-01,
 *                      verbatim in PA3/.ai_logs/pa3-session-log.md)
 * AI Contribution    : 100% AI generated / 0% human refactored (new in PA3: O5/C6/C7/M4: ciphertext at rest, decrypted for allowed callers, no keys in logs)
 * Human Modifications: None
 * Verification       : Executed by mvn -B verify (all tests pass); see PA3/secure-codebase/README.md for the test list
 *                      Human review: not reviewed line by line by the student (not a core auth/authorization/encryption file); verified by CI run 46583356581 (mvn -B verify 84/84, Compose smoke test 41/41)
 * Confidence         : Medium
 * ======================================================================================
 */
package edu.bu.cs763.helpdesk;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

import com.jayway.jsonpath.JsonPath;
import edu.bu.cs763.helpdesk.crypto.FieldEncryptor;
import edu.bu.cs763.helpdesk.service.ResponseMapper;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * O5 / C6 / C7 / M4: the license key is stored as AES-256-GCM ciphertext in the database, returned decrypted only
 * to callers allowed to see it, and never written to the logs.
 */
@ExtendWith(OutputCaptureExtension.class)
class EncryptionTest extends ApiTestSupport {

    private static final String KEY = "TEST-KEY-1234-ABCD";

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private FieldEncryptor encryptor;

    @Test
    void licenseKeyIsStoredEncryptedAndReturnedDecryptedToAllowedCallers(CapturedOutput output) throws Exception {
        String license = createLicense(5);

        // database: ciphertext only
        String stored = jdbc.queryForObject("select license_key from asset where id = ?", String.class,
                java.util.UUID.fromString(license));
        Assertions.assertNotNull(stored);
        Assertions.assertTrue(stored.startsWith(FieldEncryptor.PREFIX), stored);
        Assertions.assertFalse(stored.contains(KEY));
        Assertions.assertFalse(new String(Base64.getDecoder().decode(stored.substring(3))).contains(KEY));
        Assertions.assertEquals(KEY, encryptor.decrypt(stored, ResponseMapper.ASSET_LICENSE_KEY));

        // API: decrypted for admin, hidden from others
        mockMvc.perform(get("/api/v1/assets/" + license).with(asAdmin())).andExpect(jsonPath("$.licenseKey").value(KEY));
        mockMvc.perform(get("/api/v1/assets/" + license).with(asAlice()))
                .andExpect(jsonPath("$.licenseKey").value(org.hamcrest.Matchers.nullValue()));

        // allocation: the issued seat key is also stored encrypted, and returned to the requester decrypted
        String ticket = createTicket(List.of(Map.of("assetId", license, "quantity", 1)));
        approve(ticket);
        String issued = JsonPath.read(allocate(ticket), "$[0].issuedToken");
        Assertions.assertTrue(issued.startsWith("LIC-"));
        String storedToken = jdbc.queryForObject("select issued_token from allocation where ticket_id = ?",
                String.class, java.util.UUID.fromString(ticket));
        Assertions.assertTrue(storedToken.startsWith(FieldEncryptor.PREFIX));
        Assertions.assertFalse(storedToken.contains(issued));
        mockMvc.perform(get("/api/v1/assets/tickets/" + ticket).with(asAlice()))
                .andExpect(jsonPath("$.allocations[0].issuedToken").value(issued));

        // M4: neither the pool key nor the issued key is ever logged
        Assertions.assertFalse(output.getAll().contains(KEY), "pool key found in logs");
        Assertions.assertFalse(output.getAll().contains(issued), "issued key found in logs");
    }

    @Test
    void sameValueEncryptsDifferentlyEachTime() {
        String a = encryptor.encrypt(KEY, ResponseMapper.ASSET_LICENSE_KEY);
        String b = encryptor.encrypt(KEY, ResponseMapper.ASSET_LICENSE_KEY);
        Assertions.assertNotEquals(a, b, "a fresh nonce must be used for every value");
        Assertions.assertNotEquals(a.substring(3, 19), b.substring(3, 19), "nonces must differ");
    }

    @Test
    void ciphertextIsBoundToItsColumnAndTamperingIsDetected() {
        String c = encryptor.encrypt(KEY, ResponseMapper.ASSET_LICENSE_KEY);
        Assertions.assertThrows(IllegalStateException.class,
                () -> encryptor.decrypt(c, ResponseMapper.ALLOCATION_ISSUED_TOKEN));
        byte[] raw = Base64.getDecoder().decode(c.substring(3));
        raw[raw.length - 1] ^= 1;
        String tampered = FieldEncryptor.PREFIX + Base64.getEncoder().encodeToString(raw);
        Assertions.assertThrows(IllegalStateException.class,
                () -> encryptor.decrypt(tampered, ResponseMapper.ASSET_LICENSE_KEY));
    }

    @Test
    void refusesToStartWithoutAValidKey() {
        Assertions.assertThrows(IllegalStateException.class, () -> new FieldEncryptor(""));
        Assertions.assertThrows(IllegalStateException.class, () -> new FieldEncryptor(null));
        Assertions.assertThrows(IllegalStateException.class, () -> new FieldEncryptor("REPLACE_WITH_BASE64_32_BYTE_KEY"));
        Assertions.assertThrows(IllegalStateException.class,
                () -> new FieldEncryptor(Base64.getEncoder().encodeToString(new byte[16]))); // AES-128 is not allowed
    }
}
