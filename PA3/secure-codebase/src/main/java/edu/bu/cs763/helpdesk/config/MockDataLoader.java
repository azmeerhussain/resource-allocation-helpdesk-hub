/*
 * ======================================================================================
 * Language / Stack   : Java 21 · Spring Boot 3.3 · Spring Security 6 (OAuth2 resource server) · Spring Data JPA · PostgreSQL 16 · Maven · Docker
 * Tool               : Claude (Anthropic), model claude-opus-5-5, Claude Code-based agentic session
 * Prompt Summary     : "You're a security engineer hardening an existing codebase. Fix the security flaws without
 *                      adding any new features, and keep the API routes and behaviour the same." (student prompt PA3-01,
 *                      verbatim in PA3/.ai_logs/pa3-session-log.md)
 * AI Contribution    : 100% AI generated / 0% human refactored (PA3 hardening of the PA2 file: C3/M4: seeds as the SYSTEM caller; keys encrypted, not logged)
 * Human Modifications: None
 * Verification       : mvn -B verify (PA2 API integration tests + PA3 security tests) and smoke-test.sh against docker compose
 *                      Human review: not reviewed line by line by the student (not a core auth/authorization/encryption file); verified by CI run 46583356581 (mvn -B verify 84/84, Compose smoke test 41/41)
 * Confidence         : Medium
 * ======================================================================================
 */
package edu.bu.cs763.helpdesk.config;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import edu.bu.cs763.helpdesk.repository.AssetRepository;
import edu.bu.cs763.helpdesk.security.Caller;
import edu.bu.cs763.helpdesk.service.AssetService;
import edu.bu.cs763.helpdesk.web.dto.AssetRequest;
import java.io.InputStream;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

/**
 * Seeds the asset catalog from static mock data (mock-data/seed-assets.json) when the
 * database is empty. Enabled with helpdesk.seed=true (on in docker-compose, off in tests).
 */
@Component
@ConditionalOnProperty(name = "helpdesk.seed", havingValue = "true")
public class MockDataLoader implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(MockDataLoader.class);

    private final AssetRepository assetRepository;
    private final AssetService assetService;
    private final ObjectMapper objectMapper;

    public MockDataLoader(AssetRepository assetRepository, AssetService assetService, ObjectMapper objectMapper) {
        this.assetRepository = assetRepository;
        this.assetService = assetService;
        this.objectMapper = objectMapper;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        if (assetRepository.count() > 0) {
            return;
        }
        try (InputStream in = new ClassPathResource("mock-data/seed-assets.json").getInputStream()) {
            List<AssetRequest> seed = objectMapper.readValue(in, new TypeReference<>() { });
            // Seeding runs as the service itself (C3); keys are encrypted by AssetService and never logged (M4).
            seed.forEach(request -> assetService.create(request, Caller.SYSTEM));
            log.info("Seeded {} assets from mock data", seed.size());
        }
    }
}
