/*
 * ======================================================================================
 * Language / Stack   : Java 21 · Spring Boot 3.3 · Spring Security 6 (OAuth2 resource server) · Spring Data JPA · PostgreSQL 16 · Maven · Docker
 * Tool               : Claude (Anthropic), model claude-opus-5-5, Claude Code-based agentic session
 * Prompt Summary     : "You're a security engineer hardening an existing codebase. Fix the security flaws without
 *                      adding any new features, and keep the API routes and behaviour the same." (student prompt PA3-01,
 *                      verbatim in PA3/.ai_logs/pa3-session-log.md)
 * AI Contribution    : 100% AI generated / 0% human refactored (new in PA3: T1: per-caller request limit (429))
 * Human Modifications: None
 * Verification       : mvn -B verify (PA2 API integration tests + PA3 security tests) and smoke-test.sh against docker compose
 *                      Human review: not reviewed line by line by the student (not a core auth/authorization/encryption file); verified by CI run 46583356581 (mvn -B verify 84/84, Compose smoke test 41/41)
 * Confidence         : Medium
 * ======================================================================================
 */
package edu.bu.cs763.helpdesk.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import edu.bu.cs763.helpdesk.support.ApiErrors;
import edu.bu.cs763.helpdesk.support.LogSafe;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.Clock;
import java.util.concurrent.ConcurrentHashMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * T1 (CWE-770): a fixed-window request limit per caller (token {@code sub}, or client address when there
 * is no token). One user can no longer flood the API for everyone else. Over the limit the API answers
 * 429 with a Retry-After header. The table of callers is bounded so it cannot grow without limit.
 */
public class RateLimitFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(RateLimitFilter.class);
    static final int MAX_TRACKED_CALLERS = 10_000;
    private static final long WINDOW_MS = 60_000;

    private final int requestsPerMinute;
    private final ObjectMapper objectMapper;
    private final Clock clock;
    private final ConcurrentHashMap<String, Window> windows = new ConcurrentHashMap<>();

    public RateLimitFilter(int requestsPerMinute, ObjectMapper objectMapper, Clock clock) {
        if (requestsPerMinute < 1) {
            throw new IllegalStateException("helpdesk.rate-limit.requests-per-minute must be at least 1");
        }
        this.requestsPerMinute = requestsPerMinute;
        this.objectMapper = objectMapper;
        this.clock = clock;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String key = callerKey(request);
        if (!tryAcquire(key)) {
            log.warn("Rate limit exceeded caller={} path={}", LogSafe.of(key), LogSafe.of(request.getRequestURI()));
            response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
            response.setHeader("Retry-After", "60");
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            objectMapper.writeValue(response.getOutputStream(),
                    ApiErrors.body(HttpStatus.TOO_MANY_REQUESTS, "Too many requests, retry later"));
            return;
        }
        chain.doFilter(request, response);
    }

    /** Returns true if the caller still has budget in the current one-minute window. */
    boolean tryAcquire(String key) {
        long now = clock.millis();
        if (windows.size() >= MAX_TRACKED_CALLERS) {
            windows.entrySet().removeIf(e -> now - e.getValue().start >= WINDOW_MS);
            if (windows.size() >= MAX_TRACKED_CALLERS) {
                windows.clear();
            }
        }
        Window w = windows.compute(key, (k, old) ->
                old == null || now - old.start >= WINDOW_MS ? new Window(now) : old);
        synchronized (w) {
            return ++w.count <= requestsPerMinute;
        }
    }

    private static String callerKey(HttpServletRequest request) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && auth.getName() != null
                && !"anonymousUser".equals(auth.getName())) {
            return "sub:" + auth.getName();
        }
        return "ip:" + request.getRemoteAddr();
    }

    private static final class Window {
        final long start;
        int count;

        Window(long start) {
            this.start = start;
        }
    }
}
