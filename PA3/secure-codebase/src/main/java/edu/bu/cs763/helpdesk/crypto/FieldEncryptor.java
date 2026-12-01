/*
 * ======================================================================================
 * Language / Stack   : Java 21 · Spring Boot 3.3 · Spring Security 6 (OAuth2 resource server) · Spring Data JPA · PostgreSQL 16 · Maven · Docker
 * Tool               : Claude (Anthropic), model claude-opus-5-5, Claude Code-based agentic session
 * Prompt Summary     : "You're a security engineer hardening an existing codebase. Fix the security flaws without
 *                      adding any new features, and keep the API routes and behaviour the same." (student prompt PA3-01,
 *                      verbatim in PA3/.ai_logs/pa3-session-log.md)
 * AI Contribution    : 100% AI generated / 0% human refactored (new in PA3: C6/C7: AES-256-GCM, unique nonce, key from the environment, refuses to start without it)
 * Human Modifications: None
 * Verification       : mvn -B verify (PA2 API integration tests + PA3 security tests) and smoke-test.sh against docker compose
 *                      Human review: Azmeer Hussain, 2026-12-01 - reviewed encrypt() and decrypt(), uses AES-256-GCM with a new random 12-byte nonce each time and the column name as extra authenticated data, and refuses to start if the key is missing or isn't exactly 32 bytes
 * Confidence         : Medium
 * ======================================================================================
 */
package edu.bu.cs763.helpdesk.crypto;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * C6 / C7: AES-256-GCM encryption for the sensitive field (software license keys on assets, and the
 * issued key/token on allocations).
 * <ul>
 *   <li>The 256-bit key comes only from {@code HELPDESK_ENCRYPTION_KEY} (base64). If it is missing or is not
 *       exactly 32 bytes, this bean fails and the application refuses to start.</li>
 *   <li>Every value gets a fresh random 96-bit nonce, so the same plaintext never produces the same
 *       ciphertext.</li>
 *   <li>The column name is bound in as additional authenticated data, so a ciphertext copied into a different
 *       column fails to decrypt.</li>
 * </ul>
 * Stored format: {@code v1:} + base64(nonce || ciphertext || 128-bit tag).
 */
@Component
public class FieldEncryptor {

    public static final String PREFIX = "v1:";
    private static final String TRANSFORMATION = "AES/GCM/NoPadding";
    private static final int KEY_BYTES = 32;
    private static final int NONCE_BYTES = 12;
    private static final int TAG_BITS = 128;

    private final SecretKey key;
    private final SecureRandom random = new SecureRandom();

    public FieldEncryptor(@Value("${helpdesk.encryption.key:}") String base64Key) {
        if (base64Key == null || base64Key.isBlank()) {
            throw new IllegalStateException("HELPDESK_ENCRYPTION_KEY is not set; refusing to start");
        }
        byte[] raw;
        try {
            raw = Base64.getDecoder().decode(base64Key.trim());
        } catch (IllegalArgumentException e) {
            throw new IllegalStateException("HELPDESK_ENCRYPTION_KEY must be base64 (openssl rand -base64 32)");
        }
        if (raw.length != KEY_BYTES) {
            throw new IllegalStateException("HELPDESK_ENCRYPTION_KEY must decode to exactly 32 bytes (AES-256)");
        }
        this.key = new SecretKeySpec(raw, "AES");
    }

    /** Encrypts {@code plaintext} for the given column. Returns null for null. */
    public String encrypt(String plaintext, String column) {
        if (plaintext == null) {
            return null;
        }
        try {
            byte[] nonce = new byte[NONCE_BYTES];
            random.nextBytes(nonce);
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.ENCRYPT_MODE, key, new GCMParameterSpec(TAG_BITS, nonce));
            cipher.updateAAD(column.getBytes(StandardCharsets.UTF_8));
            byte[] ct = cipher.doFinal(plaintext.getBytes(StandardCharsets.UTF_8));
            return PREFIX + Base64.getEncoder().encodeToString(
                    ByteBuffer.allocate(nonce.length + ct.length).put(nonce).put(ct).array());
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Encryption failed", e);
        }
    }

    /** Decrypts a value written by {@link #encrypt}. Returns null for null. */
    public String decrypt(String stored, String column) {
        if (stored == null) {
            return null;
        }
        if (!stored.startsWith(PREFIX)) {
            throw new IllegalStateException("Stored value is not in the expected encrypted format");
        }
        try {
            byte[] all = Base64.getDecoder().decode(stored.substring(PREFIX.length()));
            if (all.length < NONCE_BYTES + TAG_BITS / 8) {
                throw new IllegalStateException("Stored value is too short");
            }
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(TAG_BITS, all, 0, NONCE_BYTES));
            cipher.updateAAD(column.getBytes(StandardCharsets.UTF_8));
            byte[] pt = cipher.doFinal(all, NONCE_BYTES, all.length - NONCE_BYTES);
            return new String(pt, StandardCharsets.UTF_8);
        } catch (GeneralSecurityException | IllegalArgumentException e) {
            throw new IllegalStateException("Decryption failed", e);
        }
    }
}
