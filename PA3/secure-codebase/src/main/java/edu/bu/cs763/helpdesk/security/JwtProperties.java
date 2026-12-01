/*
 * ======================================================================================
 * Language / Stack   : Java 21 · Spring Boot 3.3 · Spring Security 6 (OAuth2 resource server) · Spring Data JPA · PostgreSQL 16 · Maven · Docker
 * Tool               : Claude (Anthropic), model claude-opus-5-5, Claude Code-based agentic session
 * Prompt Summary     : "You're a security engineer hardening an existing codebase. Fix the security flaws without
 *                      adding any new features, and keep the API routes and behaviour the same." (student prompt PA3-01,
 *                      verbatim in PA3/.ai_logs/pa3-session-log.md)
 * AI Contribution    : 100% AI generated / 0% human refactored (new in PA3: C1: issuer, audience and key source from the environment)
 * Human Modifications: None
 * Verification       : mvn -B verify (PA2 API integration tests + PA3 security tests) and smoke-test.sh against docker compose
 *                      Human review: not reviewed line by line by the student (not a core auth/authorization/encryption file); verified by CI run 46583356581 (mvn -B verify 84/84, Compose smoke test 41/41)
 * Confidence         : Medium
 * ======================================================================================
 */
package edu.bu.cs763.helpdesk.security;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Token validation settings (C1). The verification key comes only from the environment:
 * either {@code JWT_JWK_SET_URI} (the issuer's JWKS URL) or {@code JWT_PUBLIC_KEY} (a PEM
 * RSA public key). Exactly one must be set, or the service refuses to start.
 *
 * @param issuer      required {@code iss} value (http://localhost:9000)
 * @param audience    required {@code aud} value (cs763-api); {@code aud} may be a list
 * @param jwkSetUri   trusted JWKS URL from the environment; never taken from a token header
 * @param publicKey   PEM-encoded RSA public key, used instead of a JWKS URL
 * @param clockSkew   allowed clock skew for exp / nbf; capped at 60 seconds
 */
@ConfigurationProperties(prefix = "helpdesk.security.jwt")
public record JwtProperties(String issuer, String audience, String jwkSetUri, String publicKey, Duration clockSkew) {

    public static final Duration MAX_CLOCK_SKEW = Duration.ofSeconds(60);

    public JwtProperties {
        if (clockSkew == null) {
            clockSkew = MAX_CLOCK_SKEW;
        }
    }
}
