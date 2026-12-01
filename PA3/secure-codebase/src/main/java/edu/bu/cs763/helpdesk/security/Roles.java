/*
 * ======================================================================================
 * Language / Stack   : Java 21 · Spring Boot 3.3 · Spring Security 6 (OAuth2 resource server) · Spring Data JPA · PostgreSQL 16 · Maven · Docker
 * Tool               : Claude (Anthropic), model claude-opus-5-5, Claude Code-based agentic session
 * Prompt Summary     : "You're a security engineer hardening an existing codebase. Fix the security flaws without
 *                      adding any new features, and keep the API routes and behaviour the same." (student prompt PA3-01,
 *                      verbatim in PA3/.ai_logs/pa3-session-log.md)
 * AI Contribution    : 100% AI generated / 0% human refactored (new in PA3: C4: the two recognised roles)
 * Human Modifications: None
 * Verification       : mvn -B verify (PA2 API integration tests + PA3 security tests) and smoke-test.sh against docker compose
 *                      Human review: not reviewed line by line by the student (not a core auth/authorization/encryption file); verified by CI run 46583356581 (mvn -B verify 84/84, Compose smoke test 41/41)
 * Confidence         : Medium
 * ======================================================================================
 */
package edu.bu.cs763.helpdesk.security;

import java.util.Set;

/**
 * The only roles this service recognises (taken from the token's {@code roles} claim).
 * Any other role value in a token is ignored, so it grants nothing (deny by default, C4).
 */
public final class Roles {

    /** Course instructors and lab faculty advisors. */
    public static final String FACULTY = "faculty_instructor";

    /** Administrators and the IT director. */
    public static final String ADMIN = "admin";

    public static final Set<String> KNOWN = Set.of(FACULTY, ADMIN);

    private Roles() {
    }
}
