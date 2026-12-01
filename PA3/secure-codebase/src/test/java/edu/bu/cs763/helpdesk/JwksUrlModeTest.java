/*
 * ======================================================================================
 * Language / Stack   : Java 21 · Spring Boot 3.3 · Spring Security 6 (OAuth2 resource server) · Spring Data JPA · PostgreSQL 16 · Maven · Docker
 * Tool               : Claude (Anthropic), model claude-opus-5-5, Claude Code-based agentic session
 * Prompt Summary     : "You're a security engineer hardening an existing codebase. Fix the security flaws without
 *                      adding any new features, and keep the API routes and behaviour the same." (student prompt PA3-01,
 *                      verbatim in PA3/.ai_logs/pa3-session-log.md)
 * AI Contribution    : 100% AI generated / 0% human refactored (new in PA3: C1: JWKS-URL mode, jku never followed, startup guards)
 * Human Modifications: None
 * Verification       : Executed by mvn -B verify (all tests pass); see PA3/secure-codebase/README.md for the test list
 *                      Human review: not reviewed line by line by the student (not a core auth/authorization/encryption file); verified by CI run 46583356581 (mvn -B verify 84/84, Compose smoke test 41/41)
 * Confidence         : Medium
 * ======================================================================================
 */
package edu.bu.cs763.helpdesk;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.nimbusds.jose.jwk.source.JWKSourceBuilder;
import com.sun.net.httpserver.HttpServer;
import edu.bu.cs763.helpdesk.security.JwtDecoderConfig;
import edu.bu.cs763.helpdesk.security.JwtProperties;
import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.BadJwtException;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;

/**
 * C1 in JWKS-URL mode (how docker compose runs it): keys are fetched only from the configured JWKS URL.
 * A token whose jku header points at an attacker's JWKS (which even serves a key with the same kid) is rejected,
 * and the attacker's server is never contacted.
 */
class JwksUrlModeTest {

    private HttpServer trusted;
    private HttpServer attacker;
    private final AtomicInteger attackerHits = new AtomicInteger();
    private JwtDecoder decoder;

    @BeforeEach
    void start() throws Exception {
        trusted = serve(TestTokens.trustedJwksJson(), null);
        attacker = serve(TestTokens.attackerJwksJson(), attackerHits);
        URI jwks = URI.create("http://127.0.0.1:" + trusted.getAddress().getPort() + "/.well-known/jwks.json");
        decoder = JwtDecoderConfig.buildDecoder(JWKSourceBuilder.create(jwks.toURL()).build(),
                TestTokens.ISSUER, TestTokens.AUDIENCE, Duration.ofSeconds(60));
    }

    @AfterEach
    void stop() {
        trusted.stop(0);
        attacker.stop(0);
    }

    @Test
    void validTokenIsAcceptedFromTrustedJwks() {
        assertEquals(TestTokens.ALICE, decoder.decode(TestTokens.alice()).getSubject());
    }

    @Test
    void allIssuerCasesBehaveTheSameInJwksMode() {
        Map<String, TestTokens.Case> cases = TestTokens.negativeCases(TestTokens.ALICE, TestTokens.BOB);
        for (TestTokens.Case c : cases.values()) {
            if (c.accept()) {
                decoder.decode(c.token());
            } else {
                assertThrows(JwtException.class, () -> decoder.decode(c.token()), c.name());
            }
        }
    }

    @Test
    void burstOfUnknownKidsIsACleanRejectionNotAServerError() {
        String unknownKid = TestTokens.negativeCases(TestTokens.ALICE, TestTokens.BOB).get("unknown_kid").token();
        for (int i = 0; i < 5; i++) {
            assertThrows(BadJwtException.class, () -> decoder.decode(unknownKid));
        }
        // the trusted key still works afterwards
        assertEquals(TestTokens.ALICE, decoder.decode(TestTokens.alice()).getSubject());
    }

    @Test
    void jkuHeaderIsNeverFollowed() {
        String evilUrl = "http://127.0.0.1:" + attacker.getAddress().getPort() + "/.well-known/jwks.json";
        String token = TestTokens.jkuToken(evilUrl);
        assertThrows(JwtException.class, () -> decoder.decode(token));
        assertEquals(0, attackerHits.get(), "the decoder must not fetch the jku URL");
    }

    @Test
    void refusesToStartWithoutAKeySourceOrWithBoth() {
        assertThrows(IllegalStateException.class, () -> new JwtDecoderConfig().jwtDecoder(
                new JwtProperties(TestTokens.ISSUER, TestTokens.AUDIENCE, "", "", null)));
        assertThrows(IllegalStateException.class, () -> new JwtDecoderConfig().jwtDecoder(
                new JwtProperties(TestTokens.ISSUER, TestTokens.AUDIENCE, "http://x/jwks", TestTokens.publicKeyPem(),
                        null)));
        assertThrows(IllegalStateException.class, () -> new JwtDecoderConfig().jwtDecoder(
                new JwtProperties(TestTokens.ISSUER, TestTokens.AUDIENCE, "file:///etc/passwd", "", null)));
    }

    @Test
    void refusesClockSkewAboveSixtySeconds() {
        assertThrows(IllegalStateException.class, () -> new JwtDecoderConfig().jwtDecoder(
                new JwtProperties(TestTokens.ISSUER, TestTokens.AUDIENCE, "", TestTokens.publicKeyPem(),
                        Duration.ofSeconds(61))));
        assertTrue(new JwtDecoderConfig().jwtDecoder(new JwtProperties(TestTokens.ISSUER, TestTokens.AUDIENCE, "",
                TestTokens.publicKeyPem(), Duration.ofSeconds(60))) != null);
    }

    private static HttpServer serve(String body, AtomicInteger hits) throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/", exchange -> {
            if (hits != null) {
                hits.incrementAndGet();
            }
            byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, bytes.length);
            exchange.getResponseBody().write(bytes);
            exchange.close();
        });
        server.start();
        return server;
    }
}
