/*
 * ======================================================================================
 * Language / Stack   : Java 21 · Spring Boot 3.3 · Spring Security 6 (OAuth2 resource server) · Spring Data JPA · PostgreSQL 16 · Maven · Docker
 * Tool               : Claude (Anthropic), model claude-opus-5-5, Claude Code-based agentic session
 * Prompt Summary     : "You're a security engineer hardening an existing codebase. Fix the security flaws without
 *                      adding any new features, and keep the API routes and behaviour the same." (student prompt PA3-01,
 *                      verbatim in PA3/.ai_logs/pa3-session-log.md)
 * AI Contribution    : 100% AI generated / 0% human refactored (new in PA3: O3/C1/C2: negative-token cases against the API)
 * Human Modifications: None
 * Verification       : Executed by mvn -B verify (all tests pass); see PA3/secure-codebase/README.md for the test list
 *                      Human review: not reviewed line by line by the student (not a core auth/authorization/encryption file); verified by CI run 46583356581 (mvn -B verify 84/84, Compose smoke test 41/41)
 * Confidence         : Medium
 * ======================================================================================
 */
package edu.bu.cs763.helpdesk;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.http.MediaType;

/**
 * O3 / C1 / C2: the mock issuer's negative-token cases (same names, same expected result), sent to a protected
 * endpoint through the real filter chain. Accepted tokens get 200; every other one gets 401 with no detail.
 */
class JwtValidationTest extends ApiTestSupport {

    static Stream<Arguments> issuerCases() {
        Map<String, TestTokens.Case> cases = TestTokens.negativeCases(TestTokens.ALICE, TestTokens.BOB);
        return cases.values().stream().map(c -> Arguments.of(c.name(), c));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("issuerCases")
    void negativeTokenCase(String name, TestTokens.Case c) throws Exception {
        var result = mockMvc.perform(get("/api/v1/assets").with(bearer(c.token())));
        if (c.accept()) {
            result.andExpect(status().isOk());
        } else {
            result.andExpect(status().isUnauthorized())
                    .andExpect(header().string("WWW-Authenticate", "Bearer"))
                    .andExpect(jsonPath("$.message").value("Authentication required"));
        }
    }

    @Test
    void everyMockIssuerCaseIsCovered() {
        var names = TestTokens.negativeCases(TestTokens.ALICE, TestTokens.BOB).keySet();
        for (String issuerCase : new String[] {"valid", "valid_other_user", "expired", "not_yet_valid", "missing_exp",
                "wrong_issuer", "wrong_audience", "valid_aud_array", "expired_2min", "alg_none",
                "hs256_key_confusion", "alg_not_allowed", "bad_signature", "tampered_payload", "unknown_kid",
                "jku_injection", "malformed"}) {
            org.junit.jupiter.api.Assertions.assertTrue(names.contains(issuerCase), issuerCase);
        }
    }

    @Test
    void missingTokenIs401OnEveryProtectedRoute() throws Exception {
        mockMvc.perform(get("/api/v1/assets")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/v1/assets/allocations")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/v1/assets/tickets")).andExpect(status().isUnauthorized());
        mockMvc.perform(post("/api/v1/assets/tickets").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(get("/actuator/info")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/something-else")).andExpect(status().isUnauthorized());
    }

    @Test
    void nonBearerSchemesAreRejected() throws Exception {
        mockMvc.perform(get("/api/v1/assets").header("Authorization", "Basic YWRtaW46YWRtaW4="))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/v1/assets").header("Authorization", "Bearer "))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void healthIsTheOnlyPublicEndpoint() throws Exception {
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"))
                .andExpect(jsonPath("$.components").doesNotExist());
    }

    @Test
    void tokenWithoutAKnownRoleCanReadCatalogButNothingElse() throws Exception {
        String user = TestTokens.plainUser();
        mockMvc.perform(get("/api/v1/assets").with(bearer(user))).andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/assets/tickets").with(bearer(user))).andExpect(status().isForbidden());
        mockMvc.perform(get("/api/v1/assets/allocations").with(bearer(user))).andExpect(status().isForbidden());
        mockMvc.perform(post("/api/v1/assets/tickets").with(bearer(user))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"items\":[]}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void scopeClaimDoesNotGrantRoles() throws Exception {
        // tampered_payload sets scope=admin; a correctly signed token whose roles say "user" must not be admin
        String user = TestTokens.issue("mallory", "user", "ADMIN", "ROLE_admin");
        mockMvc.perform(post("/api/v1/assets").with(bearer(user))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"x\",\"category\":\"LAPTOP\"}"))
                .andExpect(status().isForbidden());
    }
}
