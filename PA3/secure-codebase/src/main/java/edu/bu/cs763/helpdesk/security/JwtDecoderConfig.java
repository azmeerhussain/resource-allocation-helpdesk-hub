/*
 * ======================================================================================
 * Language / Stack   : Java 21 · Spring Boot 3.3 · Spring Security 6 (OAuth2 resource server) · Spring Data JPA · PostgreSQL 16 · Maven · Docker
 * Tool               : Claude (Anthropic), model claude-opus-5-5, Claude Code-based agentic session
 * Prompt Summary     : "You're a security engineer hardening an existing codebase. Fix the security flaws without
 *                      adding any new features, and keep the API routes and behaviour the same." (student prompt PA3-01,
 *                      verbatim in PA3/.ai_logs/pa3-session-log.md)
 * AI Contribution    : 100% AI generated / 0% human refactored (new in PA3: C1: RS256-only JWT validation, trusted key source only, iss/aud/exp/nbf with <= 60 s skew)
 * Human Modifications: None
 * Verification       : mvn -B verify (PA2 API integration tests + PA3 security tests) and smoke-test.sh against docker compose
 *                      Human review: Azmeer Hussain, 2026-12-01 - reviewed buildDecoder() and StrictKeySelector, only accepts RS256 with a known key ID, ignores any key or key URL in the token header (jku, jwk, x5u, x5c), checks iss, aud, exp and sub with at most 60 seconds of skew, and refuses to start without the issuer key
 * Confidence         : Medium
 * ======================================================================================
 */
package edu.bu.cs763.helpdesk.security;

import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.KeySourceException;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.KeyUse;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.jwk.source.JWKSourceBuilder;
import com.nimbusds.jose.jwk.source.RateLimitReachedException;
import com.nimbusds.jose.proc.JWSKeySelector;
import com.nimbusds.jose.proc.JWSVerificationKeySelector;
import com.nimbusds.jose.proc.SecurityContext;
import com.nimbusds.jwt.proc.DefaultJWTProcessor;
import java.net.URI;
import java.net.URL;
import java.security.Key;
import java.security.KeyFactory;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.X509EncodedKeySpec;
import java.time.Duration;
import java.util.Base64;
import java.util.List;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtIssuerValidator;
import org.springframework.security.oauth2.jwt.JwtTimestampValidator;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;

/**
 * C1: builds the only JWT decoder the service uses.
 * <ul>
 *   <li>Algorithm allowlist: RS256 only. {@code none}, HS256, PS256, ES256 and anything else are rejected.</li>
 *   <li>Keys come only from the configured JWKS URL or PEM public key (environment). Header parameters that
 *       carry or point at keys ({@code jku}, {@code jwk}, {@code x5u}, {@code x5c}) cause rejection and are
 *       never followed.</li>
 *   <li>A {@code kid} is required and must match a key in the trusted key set (unknown kids are rejected).</li>
 *   <li>Claims: {@code iss} must equal the configured issuer, {@code aud} (string or list) must contain the
 *       audience, {@code exp} and {@code sub} are required, {@code exp}/{@code nbf} are checked with a clock
 *       skew of at most 60 seconds.</li>
 * </ul>
 */
@Configuration
@EnableConfigurationProperties(JwtProperties.class)
public class JwtDecoderConfig {

    static final JWSAlgorithm ALLOWED_ALG = JWSAlgorithm.RS256;

    @Bean
    public JwtDecoder jwtDecoder(JwtProperties properties) {
        return buildDecoder(keySource(properties), properties.issuer(), properties.audience(), properties.clockSkew());
    }

    /** Builds the decoder for a given trusted key source. Package-visible so tests can use the same code path. */
    public static JwtDecoder buildDecoder(JWKSource<SecurityContext> keySource, String issuer, String audience,
                                          Duration clockSkew) {
        requireText(issuer, "helpdesk.security.jwt.issuer (JWT_ISSUER)");
        requireText(audience, "helpdesk.security.jwt.audience (JWT_AUDIENCE)");
        if (clockSkew == null || clockSkew.isNegative() || clockSkew.compareTo(JwtProperties.MAX_CLOCK_SKEW) > 0) {
            throw new IllegalStateException("JWT clock skew must be between 0 and 60 seconds");
        }

        DefaultJWTProcessor<SecurityContext> processor = new DefaultJWTProcessor<>();
        processor.setJWSKeySelector(new StrictKeySelector(keySource));
        // Claim checks are done by the Spring validators below (same as NimbusJwtDecoder's own builder).
        processor.setJWTClaimsSetVerifier((claims, context) -> { });

        NimbusJwtDecoder decoder = new NimbusJwtDecoder(processor);
        decoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(List.of(
                new JwtTimestampValidator(clockSkew),
                new JwtIssuerValidator(issuer),
                required("exp", jwt -> jwt.getExpiresAt() != null),
                required("sub", jwt -> jwt.getSubject() != null && !jwt.getSubject().isBlank()),
                required("aud", jwt -> jwt.getAudience() != null && jwt.getAudience().contains(audience)))));
        return decoder;
    }

    /** Resolves the trusted key source from the environment, or refuses to start. */
    static JWKSource<SecurityContext> keySource(JwtProperties properties) {
        boolean hasJwks = hasText(properties.jwkSetUri());
        boolean hasPem = hasText(properties.publicKey());
        if (hasJwks == hasPem) {
            throw new IllegalStateException(
                    "Set exactly one of JWT_JWK_SET_URI or JWT_PUBLIC_KEY so tokens can be verified");
        }
        if (hasJwks) {
            URI uri = URI.create(properties.jwkSetUri().trim());
            if (!"http".equals(uri.getScheme()) && !"https".equals(uri.getScheme())) {
                throw new IllegalStateException("JWT_JWK_SET_URI must be an http(s) URL");
            }
            try {
                URL url = uri.toURL();
                return JWKSourceBuilder.create(url).retrying(true).build();
            } catch (java.net.MalformedURLException e) {
                throw new IllegalStateException("JWT_JWK_SET_URI is not a valid URL", e);
            }
        }
        return new ImmutableJWKSet<>(new JWKSet(rsaJwkFromPem(properties.publicKey())));
    }

    /** Turns a PEM RSA public key into a JWK whose kid is the RFC 7638 thumbprint (as the mock issuer uses). */
    public static RSAKey rsaJwkFromPem(String pem) {
        try {
            String base64 = pem.replace("-----BEGIN PUBLIC KEY-----", "")
                    .replace("-----END PUBLIC KEY-----", "")
                    .replaceAll("\\s", "");
            byte[] der = Base64.getDecoder().decode(base64);
            RSAPublicKey key = (RSAPublicKey) KeyFactory.getInstance("RSA").generatePublic(new X509EncodedKeySpec(der));
            if (key.getModulus().bitLength() < 2048) {
                throw new IllegalStateException("JWT_PUBLIC_KEY must be an RSA key of at least 2048 bits");
            }
            return new RSAKey.Builder(key)
                    .keyUse(KeyUse.SIGNATURE)
                    .algorithm(ALLOWED_ALG)
                    .keyIDFromThumbprint()
                    .build();
        } catch (IllegalStateException e) {
            throw e;
        } catch (Exception e) {
            throw new IllegalStateException("JWT_PUBLIC_KEY is not a valid PEM RSA public key", e);
        }
    }

    private static OAuth2TokenValidator<Jwt> required(String claim, java.util.function.Predicate<Jwt> check) {
        OAuth2Error error = new OAuth2Error("invalid_token", "The " + claim + " claim is missing or invalid", null);
        return jwt -> check.test(jwt) ? OAuth2TokenValidatorResult.success() : OAuth2TokenValidatorResult.failure(error);
    }

    private static boolean hasText(String s) {
        return s != null && !s.isBlank();
    }

    private static void requireText(String s, String name) {
        if (!hasText(s)) {
            throw new IllegalStateException(name + " must be set");
        }
    }

    /**
     * Key selector that only ever returns keys from the trusted key source, only for RS256, and only for a
     * kid that the key source knows. Returning no keys makes the processor reject the token.
     */
    static final class StrictKeySelector implements JWSKeySelector<SecurityContext> {

        private final JWSVerificationKeySelector<SecurityContext> delegate;

        StrictKeySelector(JWKSource<SecurityContext> keySource) {
            this.delegate = new JWSVerificationKeySelector<>(ALLOWED_ALG, keySource);
        }

        @Override
        public List<? extends Key> selectJWSKeys(JWSHeader header, SecurityContext context) throws KeySourceException {
            if (!ALLOWED_ALG.equals(header.getAlgorithm())) {
                return List.of();
            }
            // Never trust key material or key locations supplied by the token itself.
            if (header.getJWKURL() != null || header.getJWK() != null
                    || header.getX509CertURL() != null || header.getX509CertChain() != null) {
                return List.of();
            }
            if (header.getKeyID() == null || header.getKeyID().isBlank()) {
                return List.of();
            }
            try {
                return delegate.selectJWSKeys(header, context);
            } catch (RateLimitReachedException e) {
                // Unknown kids make the JWKS source refetch, which is rate limited. A burst of unknown-kid
                // tokens is an attack pattern, not a server fault: reject the token as having no trusted key.
                return List.of();
            }
        }
    }
}
