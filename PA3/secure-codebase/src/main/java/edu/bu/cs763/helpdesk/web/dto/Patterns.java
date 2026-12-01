/*
 * ======================================================================================
 * Language / Stack   : Java 21 · Spring Boot 3.3 · Spring Security 6 (OAuth2 resource server) · Spring Data JPA · PostgreSQL 16 · Maven · Docker
 * Tool               : Claude (Anthropic), model claude-opus-5-5, Claude Code-based agentic session
 * Prompt Summary     : "You're a security engineer hardening an existing codebase. Fix the security flaws without
 *                      adding any new features, and keep the API routes and behaviour the same." (student prompt PA3-01,
 *                      verbatim in PA3/.ai_logs/pa3-session-log.md)
 * AI Contribution    : 100% AI generated / 0% human refactored (new in PA3: C8/T2: allowed-character rules)
 * Human Modifications: None
 * Verification       : mvn -B verify (PA2 API integration tests + PA3 security tests) and smoke-test.sh against docker compose
 *                      Human review: not reviewed line by line by the student (not a core auth/authorization/encryption file); verified by CI run 46583356581 (mvn -B verify 84/84, Compose smoke test 41/41)
 * Confidence         : Medium
 * ======================================================================================
 */
package edu.bu.cs763.helpdesk.web.dto;

/** Allowed-character rules shared by the request DTOs (C8). */
public final class Patterns {

    /** Course, lab and department program IDs, e.g. CS763-F26, LAB-SEC, MET-CS. */
    public static final String UNIT_ID = "^[A-Za-z0-9_-]{1,50}$";

    /** Free text on one line: no control characters (also blocks CR/LF log injection at the source, T2). */
    public static final String SINGLE_LINE = "^[^\\p{Cntrl}\\u2028\\u2029]*$";

    /** Multi-line free text: tabs and new lines allowed, other control characters rejected. */
    public static final String MULTI_LINE = "^[^\\p{Cntrl}&&[^\\r\\n\\t]]*$";

    /** License keys: printable ASCII only. */
    public static final String LICENSE_KEY = "^[\\x20-\\x7E]{1,200}$";

    private Patterns() {
    }
}
