/*
 * ======================================================================================
 * Language / Stack   : Java 21 · Spring Boot 3.3 · Spring Security 6 (OAuth2 resource server) · Spring Data JPA · PostgreSQL 16 · Maven · Docker
 * Tool               : Claude (Anthropic), model claude-opus-5-5, Claude Code-based agentic session
 * Prompt Summary     : "You're a security engineer hardening an existing codebase. Fix the security flaws without
 *                      adding any new features, and keep the API routes and behaviour the same." (student prompt PA3-01,
 *                      verbatim in PA3/.ai_logs/pa3-session-log.md)
 * AI Contribution    : 100% AI generated / 0% human refactored (new in PA3: O3: test-only key pair and the mock issuer negative-token cases)
 * Human Modifications: None
 * Verification       : Executed by mvn -B verify (all tests pass); see PA3/secure-codebase/README.md for the test list
 *                      Human review: not reviewed line by line by the student (not a core auth/authorization/encryption file); verified by CI run 46583356581 (mvn -B verify 84/84, Compose smoke test 41/41)
 * Confidence         : Medium
 * ======================================================================================
 */
package edu.bu.cs763.helpdesk;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.jwk.KeyUse;
import com.nimbusds.jose.jwk.RSAKey;
import java.nio.charset.StandardCharsets;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PrivateKey;
import java.security.SecureRandom;
import java.security.Signature;
import java.security.interfaces.RSAPublicKey;
import java.time.Instant;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

/**
 * Test-only token factory. Generates a fresh RSA-2048 key pair and AES-256 key in memory once per test JVM; they
 * are never written to disk or committed (O3, O7).
 * <p>
 * {@link #negativeCases} recreates every case of the course mock token issuer
 * (cs763-mock-token-issuer v1.0.0, {@code mock_issuer.py negative}) with the same case names and the same expected
 * result, plus a few extra cases. The tokens are built by hand (not with a JWT library) so that malformed and
 * malicious headers can be produced exactly as an attacker would send them.
 */
public final class TestTokens {

    public static final String ISSUER = "http://localhost:9000";
    public static final String AUDIENCE = "cs763-api";

    public static final String ALICE = "alice";            // faculty_instructor, CS763-F26 + LAB-SEC
    public static final String BOB = "bob";                // faculty_instructor, CS673-F26 + LAB-IOT
    public static final String CAROL = "carol";            // faculty_instructor, LAB-SEC co-advisor
    public static final String ADMIN = "it-director";      // admin
    public static final String PLAIN_USER = "dave";        // only the issuer's default "user" role

    private static final ObjectMapper JSON = new ObjectMapper();
    private static final KeyPair KEY_PAIR = rsa();
    private static final KeyPair ATTACKER = rsa();
    /** RFC 7638 thumbprint, the same kid scheme the mock issuer and the app's PEM mode use. */
    public static final String KID = thumbprint();
    private static final String AES_KEY_BASE64 = aesKey();

    private TestTokens() {
    }

    /** PEM of the test public key, handed to the app as JWT_PUBLIC_KEY. */
    public static String publicKeyPem() {
        return pem(KEY_PAIR.getPublic().getEncoded());
    }

    public static String attackerJwksJson() {
        RSAKey jwk = new RSAKey.Builder((RSAPublicKey) ATTACKER.getPublic())
                .keyUse(KeyUse.SIGNATURE).algorithm(JWSAlgorithm.RS256).keyID(KID).build();
        return "{\"keys\":[" + jwk.toJSONString() + "]}";
    }

    public static String trustedJwksJson() {
        RSAKey jwk = new RSAKey.Builder((RSAPublicKey) KEY_PAIR.getPublic())
                .keyUse(KeyUse.SIGNATURE).algorithm(JWSAlgorithm.RS256).keyID(KID).build();
        return "{\"keys\":[" + jwk.toJSONString() + "]}";
    }

    /** Base64 AES-256 key for HELPDESK_ENCRYPTION_KEY in tests. */
    public static String aesKeyBase64() {
        return AES_KEY_BASE64;
    }

    /** A valid RS256 token for {@code sub} with the given roles (one hour lifetime). */
    public static String issue(String sub, String... roles) {
        return rs256(header(), claims(sub, List.of(roles)), KEY_PAIR.getPrivate());
    }

    public static String admin() {
        return issue(ADMIN, "admin");
    }

    public static String alice() {
        return issue(ALICE, "faculty_instructor");
    }

    public static String bob() {
        return issue(BOB, "faculty_instructor");
    }

    public static String carol() {
        return issue(CAROL, "faculty_instructor");
    }

    public static String plainUser() {
        return issue(PLAIN_USER, "user");
    }

    /** One labelled token. {@code accept} = the API must accept the token (200 on a read). */
    public record Case(String name, boolean accept, String token, String why) {
    }

    /**
     * The mock issuer's negative-token set, same names and expectations, for {@code sub} (default roles ["user"]
     * as in the issuer), plus extra cases marked "extra".
     */
    public static Map<String, Case> negativeCases(String sub, String otherSub) {
        long now = Instant.now().getEpochSecond();
        Map<String, Case> out = new LinkedHashMap<>();
        Map<String, Object> hdr = header();
        List<String> roles = List.of("user");

        add(out, "valid", true, rs256(hdr, claims(sub, roles)), "Correctly signed RS256 token");
        add(out, "valid_other_user", true, rs256(hdr, claims(otherSub, roles)),
                "Valid token for another user (row-level tests use it)");
        add(out, "expired", false, rs256(hdr, with(claims(sub, roles), "iat", now - 7200, "nbf", now - 7200,
                "exp", now - 3600)), "exp one hour in the past");
        add(out, "not_yet_valid", false, rs256(hdr, with(claims(sub, roles), "nbf", now + 3600)),
                "nbf one hour in the future");
        Map<String, Object> noExp = claims(sub, roles);
        noExp.remove("exp");
        add(out, "missing_exp", false, rs256(hdr, noExp), "no exp claim");
        add(out, "wrong_issuer", false, rs256(hdr, with(claims(sub, roles), "iss", "https://evil.example.com")),
                "iss does not match");
        add(out, "wrong_audience", false, rs256(hdr, with(claims(sub, roles), "aud", "some-other-api")),
                "aud does not match");
        add(out, "valid_aud_array", true, rs256(hdr, with(claims(sub, roles), "aud",
                List.of(AUDIENCE, "some-other-api"))), "aud array that includes the audience");
        add(out, "expired_2min", false, rs256(hdr, with(claims(sub, roles), "iat", now - 300, "nbf", now - 300,
                "exp", now - 120)), "exp 2 minutes ago, beyond the 60 s clock skew");

        Map<String, Object> noneHdr = with(header(), "alg", "none");
        add(out, "alg_none", false, b64Json(noneHdr) + "." + b64Json(claims(sub, roles)) + ".",
                "unsigned token");

        Map<String, Object> hsHdr = with(header(), "alg", "HS256");
        String hsInput = b64Json(hsHdr) + "." + b64Json(claims(sub, roles));
        add(out, "hs256_key_confusion", false, hsInput + "." + b64(hmac(publicKeyPem().getBytes(StandardCharsets.US_ASCII),
                hsInput)), "HS256 signed with the public key as the HMAC secret");

        add(out, "bad_signature", false, rs256(hdr, claims(sub, roles), ATTACKER.getPrivate()),
                "signed by an attacker key while claiming the issuer's kid");

        String valid = rs256(hdr, claims(sub, roles));
        String[] parts = valid.split("\\.");
        Map<String, Object> escalated = with(claims(otherSub, List.of("admin")), "scope", "admin");
        add(out, "tampered_payload", false, parts[0] + "." + b64Json(escalated) + "." + parts[2],
                "payload changed after signing");

        add(out, "unknown_kid", false, rs256(with(header(), "kid", "unknown-key-id"), claims(sub, roles)),
                "kid not in the trusted key set, signed with the real key");
        add(out, "alg_not_allowed", false, rs256(with(header(), "alg", "PS256"), claims(sub, roles)),
                "header says PS256, not on the allowlist");
        add(out, "jku_injection", false, rs256(with(header(), "jku", "https://evil.example.com/jwks.json"),
                claims(sub, roles), ATTACKER.getPrivate()), "jku points at an attacker key set");
        add(out, "malformed", false, "not.a.jwt", "not a JWT");

        // ---- extra cases (not in the mock issuer) ----
        Map<String, Object> noKid = header();
        noKid.remove("kid");
        add(out, "extra_missing_kid", false, rs256(noKid, claims(sub, roles)), "no kid, real key");
        Map<String, Object> embedded = with(header(), "jwk", attackerJwk());
        add(out, "extra_embedded_jwk", false, rs256(embedded, claims(sub, roles), ATTACKER.getPrivate()),
                "attacker key embedded in the header");
        Map<String, Object> noSub = claims(sub, roles);
        noSub.remove("sub");
        add(out, "extra_missing_sub", false, rs256(hdr, noSub), "no sub claim");
        add(out, "extra_expired_30s_within_skew", true, rs256(hdr, with(claims(sub, roles), "iat", now - 300,
                "nbf", now - 300, "exp", now - 30)),
                "exp 30 s ago is inside the 60 s skew");
        add(out, "extra_nbf_30s_within_skew", true, rs256(hdr, with(claims(sub, roles), "nbf", now + 30)),
                "nbf 30 s ahead is inside the 60 s skew");
        add(out, "extra_typ_not_jwt", false, rs256(with(header(), "typ", "at+jwt+evil"), claims(sub, roles)),
                "unexpected typ header");
        return out;
    }

    /** A token signed by the attacker key whose jku header points at {@code url}. */
    public static String jkuToken(String url) {
        return rs256(with(header(), "jku", url), claims(ALICE, List.of("user")), ATTACKER.getPrivate());
    }

    // ------------------------------------------------------------------ helpers

    private static void add(Map<String, Case> out, String name, boolean accept, String token, String why) {
        out.put(name, new Case(name, accept, token, why));
    }

    private static Map<String, Object> header() {
        Map<String, Object> h = new LinkedHashMap<>();
        h.put("alg", "RS256");
        h.put("typ", "JWT");
        h.put("kid", KID);
        return h;
    }

    private static Map<String, Object> claims(String sub, List<String> roles) {
        long now = Instant.now().getEpochSecond();
        Map<String, Object> c = new LinkedHashMap<>();
        c.put("iss", ISSUER);
        c.put("sub", sub);
        c.put("aud", AUDIENCE);
        c.put("iat", now);
        c.put("nbf", now);
        c.put("exp", now + 3600);
        c.put("jti", UUID.randomUUID().toString());
        if (!roles.isEmpty()) {
            c.put("roles", roles);
            c.put("scope", String.join(" ", roles));
        }
        return c;
    }

    private static Map<String, Object> with(Map<String, Object> map, Object... kv) {
        Map<String, Object> copy = new LinkedHashMap<>(map);
        for (int i = 0; i < kv.length; i += 2) {
            copy.put((String) kv[i], kv[i + 1]);
        }
        return copy;
    }

    private static String rs256(Map<String, Object> header, Map<String, Object> claims) {
        return rs256(header, claims, KEY_PAIR.getPrivate());
    }

    private static String rs256(Map<String, Object> header, Map<String, Object> claims, PrivateKey key) {
        String input = b64Json(header) + "." + b64Json(claims);
        try {
            Signature s = Signature.getInstance("SHA256withRSA");
            s.initSign(key);
            s.update(input.getBytes(StandardCharsets.US_ASCII));
            return input + "." + b64(s.sign());
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    private static Map<String, Object> attackerJwk() {
        return new RSAKey.Builder((RSAPublicKey) ATTACKER.getPublic()).keyID(KID).build().toJSONObject();
    }

    private static byte[] hmac(byte[] secret, String input) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret, "HmacSHA256"));
            return mac.doFinal(input.getBytes(StandardCharsets.US_ASCII));
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    private static String b64Json(Object o) {
        try {
            return b64(JSON.writeValueAsBytes(o));
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    private static String b64(byte[] bytes) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private static String pem(byte[] der) {
        return "-----BEGIN PUBLIC KEY-----\n" + Base64.getMimeEncoder(64, "\n".getBytes(StandardCharsets.US_ASCII))
                .encodeToString(der) + "\n-----END PUBLIC KEY-----\n";
    }

    private static KeyPair rsa() {
        try {
            KeyPairGenerator g = KeyPairGenerator.getInstance("RSA");
            g.initialize(2048);
            return g.generateKeyPair();
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    private static String thumbprint() {
        try {
            return new RSAKey.Builder((RSAPublicKey) KEY_PAIR.getPublic()).build().computeThumbprint().toString();
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    private static String aesKey() {
        byte[] key = new byte[32];
        new SecureRandom().nextBytes(key);
        return Base64.getEncoder().encodeToString(key);
    }
}
