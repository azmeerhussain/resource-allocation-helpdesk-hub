/*
 * ======================================================================================
 * Language / Stack   : Java 21 · Spring Boot 3.3 · Spring Security 6 (OAuth2 resource server) · Spring Data JPA · PostgreSQL 16 · Maven · Docker
 * Tool               : Claude (Anthropic), model claude-opus-5-5, Claude Code-based agentic session
 * Prompt Summary     : "You're a security engineer hardening an existing codebase. Fix the security flaws without
 *                      adding any new features, and keep the API routes and behaviour the same." (student prompt PA3-01,
 *                      verbatim in PA3/.ai_logs/pa3-session-log.md)
 * AI Contribution    : 100% AI generated / 0% human refactored (new in PA3: T1/T2: rate limit and log sanitiser)
 * Human Modifications: None
 * Verification       : Executed by mvn -B verify (all tests pass); see PA3/secure-codebase/README.md for the test list
 *                      Human review: not reviewed line by line by the student (not a core auth/authorization/encryption file); verified by CI run 46583356581 (mvn -B verify 84/84, Compose smoke test 41/41)
 * Confidence         : Medium
 * ======================================================================================
 */
package edu.bu.cs763.helpdesk;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.databind.ObjectMapper;
import edu.bu.cs763.helpdesk.security.RateLimitFilter;
import edu.bu.cs763.helpdesk.support.LogSafe;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

/** T1 (rate limit) and T2 (log injection) unit tests. */
class SecurityUnitTest {

    @Test
    void logSafeNeutralisesLineBreaksAndControlCharacters() {
        assertEquals("a_INFO fake", LogSafe.of("a\nINFO fake"));
        assertEquals("a__b", LogSafe.of("a\r\nb"));
        assertEquals("x_y_z", LogSafe.of("x y\u0000z"));
        assertEquals("null", LogSafe.of(null));
        assertTrue(LogSafe.of("x".repeat(1000)).length() <= 203);
        assertFalse(LogSafe.of("\u001b[31mred").contains("\u001b"));
    }

    @Test
    void rateLimitReturns429AfterTheBudgetAndResetsNextWindow() throws Exception {
        MutableClock clock = new MutableClock();
        RateLimitFilter filter = new RateLimitFilter(3, new ObjectMapper(), clock);
        for (int i = 0; i < 3; i++) {
            assertEquals(200, call(filter));
        }
        MockHttpServletResponse limited = new MockHttpServletResponse();
        filter.doFilter(request(), limited, new MockFilterChain());
        assertEquals(429, limited.getStatus());
        assertEquals("60", limited.getHeader("Retry-After"));
        assertTrue(limited.getContentAsString().contains("\"status\":429"));

        clock.advance(Duration.ofSeconds(61));
        assertEquals(200, call(filter));
    }

    @Test
    void rateLimitIsPerCaller() throws Exception {
        RateLimitFilter filter = new RateLimitFilter(1, new ObjectMapper(), Clock.systemUTC());
        MockHttpServletRequest a = request();
        a.setRemoteAddr("10.0.0.1");
        MockHttpServletRequest b = request();
        b.setRemoteAddr("10.0.0.2");
        MockHttpServletResponse r1 = new MockHttpServletResponse();
        filter.doFilter(a, r1, new MockFilterChain());
        MockHttpServletResponse r2 = new MockHttpServletResponse();
        filter.doFilter(b, r2, new MockFilterChain());
        assertEquals(200, r1.getStatus());
        assertEquals(200, r2.getStatus());
    }

    @Test
    void rateLimitMustBePositive() {
        assertThrows(IllegalStateException.class, () -> new RateLimitFilter(0, new ObjectMapper(), Clock.systemUTC()));
    }

    private static int call(RateLimitFilter filter) throws Exception {
        MockHttpServletResponse response = new MockHttpServletResponse();
        filter.doFilter(request(), response, new MockFilterChain());
        return response.getStatus();
    }

    private static MockHttpServletRequest request() {
        MockHttpServletRequest r = new MockHttpServletRequest("GET", "/api/v1/assets");
        r.setRemoteAddr("10.0.0.9");
        return r;
    }

    private static final class MutableClock extends Clock {
        private Instant now = Instant.parse("2026-12-01T00:00:00Z");

        void advance(Duration d) {
            now = now.plus(d);
        }

        @Override
        public ZoneOffset getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(java.time.ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return now;
        }
    }
}
