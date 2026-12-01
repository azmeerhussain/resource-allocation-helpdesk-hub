/*
 * ======================================================================================
 * Language / Stack   : Java 21 · Spring Boot 3.3 · Spring Security 6 (OAuth2 resource server) · Spring Data JPA · PostgreSQL 16 · Maven · Docker
 * Tool               : Claude (Anthropic), model claude-opus-5-5, Claude Code-based agentic session
 * Prompt Summary     : "You're a security engineer hardening an existing codebase. Fix the security flaws without
 *                      adding any new features, and keep the API routes and behaviour the same." (student prompt PA3-01,
 *                      verbatim in PA3/.ai_logs/pa3-session-log.md)
 * AI Contribution    : 100% AI generated / 0% human refactored (new in PA3: C5: sub -> linked courses/labs from the mock directory)
 * Human Modifications: None
 * Verification       : mvn -B verify (PA2 API integration tests + PA3 security tests) and smoke-test.sh against docker compose
 *                      Human review: not reviewed line by line by the student (not a core auth/authorization/encryption file); verified by CI run 46583356581 (mvn -B verify 84/84, Compose smoke test 41/41)
 * Confidence         : Medium
 * ======================================================================================
 */
package edu.bu.cs763.helpdesk.config;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

/**
 * Stand-in for the campus directory: which courses and labs each faculty member (by token {@code sub}) is
 * linked to. Read from {@code mock-data/academic-units.json}, where every course lists its
 * {@code instructorSubs} and every lab its {@code facultyAdvisorSubs}. Used for the allocation visibility
 * rule (C5): a faculty_instructor only sees allocations for courses or labs they are linked to.
 */
@Component
public class AcademicDirectory {

    private final Map<String, Set<String>> coursesBySub = new HashMap<>();
    private final Map<String, Set<String>> labsBySub = new HashMap<>();

    public AcademicDirectory(ObjectMapper objectMapper) throws IOException {
        try (InputStream in = new ClassPathResource("mock-data/academic-units.json").getInputStream()) {
            JsonNode root = objectMapper.readTree(in);
            index(root.path("courses"), "instructorSubs", coursesBySub);
            index(root.path("labs"), "facultyAdvisorSubs", labsBySub);
        }
    }

    private static void index(JsonNode units, String subsField, Map<String, Set<String>> target) {
        for (JsonNode unit : units) {
            String id = unit.path("id").asText(null);
            if (id == null) {
                continue;
            }
            for (JsonNode sub : unit.path(subsField)) {
                target.computeIfAbsent(sub.asText(), k -> new HashSet<>()).add(id);
            }
        }
    }

    public Set<String> coursesFor(String sub) {
        return Set.copyOf(coursesBySub.getOrDefault(sub, Set.of()));
    }

    public Set<String> labsFor(String sub) {
        return Set.copyOf(labsBySub.getOrDefault(sub, Set.of()));
    }
}
