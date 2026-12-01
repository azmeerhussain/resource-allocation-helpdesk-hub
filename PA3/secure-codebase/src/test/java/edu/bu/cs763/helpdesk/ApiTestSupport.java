/*
 * ======================================================================================
 * Language / Stack   : Java 21 · Spring Boot 3.3 · Spring Security 6 (OAuth2 resource server) · Spring Data JPA · PostgreSQL 16 · Maven · Docker
 * Tool               : Claude (Anthropic), model claude-opus-5-5, Claude Code-based agentic session
 * Prompt Summary     : "You're a security engineer hardening an existing codebase. Fix the security flaws without
 *                      adding any new features, and keep the API routes and behaviour the same." (student prompt PA3-01,
 *                      verbatim in PA3/.ai_logs/pa3-session-log.md)
 * AI Contribution    : 100% AI generated / 0% human refactored (PA3 hardening of the PA2 file: O2: helpers send valid RS256 tokens; test-only keys generated in memory)
 * Human Modifications: None
 * Verification       : Executed by mvn -B verify (all tests pass); see PA3/secure-codebase/README.md for the test list
 *                      Human review: not reviewed line by line by the student (not a core auth/authorization/encryption file); verified by CI run 46583356581 (mvn -B verify 84/84, Compose smoke test 41/41)
 * Confidence         : Medium
 * ======================================================================================
 */
package edu.bu.cs763.helpdesk;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jayway.jsonpath.JsonPath;
import edu.bu.cs763.helpdesk.repository.AllocationRepository;
import edu.bu.cs763.helpdesk.repository.AssetRepository;
import edu.bu.cs763.helpdesk.repository.TicketEventRepository;
import edu.bu.cs763.helpdesk.repository.TicketRepository;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

/**
 * Shared setup and helpers for the API integration tests (full Spring context + H2 in PostgreSQL mode).
 * PA3: the real security filter chain and JWT decoder run in every test. Requests carry real RS256 bearer tokens
 * signed with a test-only key pair generated in memory ({@link TestTokens}); the app is configured with that
 * public key (JWT_PUBLIC_KEY) and a random test AES key (HELPDESK_ENCRYPTION_KEY). Nothing secret is committed.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
abstract class ApiTestSupport {

    @DynamicPropertySource
    static void testKeys(DynamicPropertyRegistry registry) {
        registry.add("helpdesk.security.jwt.public-key", TestTokens::publicKeyPem);
        registry.add("helpdesk.encryption.key", TestTokens::aesKeyBase64);
    }

    @Autowired
    protected MockMvc mockMvc;

    @Autowired
    protected ObjectMapper objectMapper;

    @Autowired
    protected AssetRepository assetRepository;

    @Autowired
    protected TicketRepository ticketRepository;

    @Autowired
    protected TicketEventRepository ticketEventRepository;

    @Autowired
    protected AllocationRepository allocationRepository;

    @BeforeEach
    void cleanDatabase() {
        allocationRepository.deleteAll();
        ticketEventRepository.deleteAll();
        ticketRepository.deleteAll();
        assetRepository.deleteAll();
    }

    // ---- bearer tokens (O2: the PA2 tests now send valid tokens) ----

    protected static RequestPostProcessor bearer(String token) {
        return request -> {
            request.addHeader("Authorization", "Bearer " + token);
            return request;
        };
    }

    /** admin (IT director / administrator). */
    protected static RequestPostProcessor asAdmin() {
        return bearer(TestTokens.admin());
    }

    /** faculty_instructor alice: teaches CS763-F26, advises LAB-SEC; owns the tickets created by createTicket. */
    protected static RequestPostProcessor asAlice() {
        return bearer(TestTokens.alice());
    }

    /** faculty_instructor bob: CS673-F26 / LAB-IOT; a different user than alice. */
    protected static RequestPostProcessor asBob() {
        return bearer(TestTokens.bob());
    }

    protected String json(Object body) throws Exception {
        return objectMapper.writeValueAsString(body);
    }

    protected String createAsset(Map<String, Object> body) throws Exception {
        String response = mockMvc.perform(post("/api/v1/assets").with(asAdmin())
                        .contentType(MediaType.APPLICATION_JSON).content(json(body)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(response, "$.id");
    }

    protected String createLaptop(int stock) throws Exception {
        return createAsset(Map.of("name", "Test Laptop", "category", "LAPTOP", "totalStock", stock,
                "departmentProgram", "MET-CS", "courseId", "CS763-F26", "maxCheckoutDays", 7));
    }

    protected String createVoucher(double balance) throws Exception {
        return createAsset(Map.of("name", "Cloud Credits", "category", "CLOUD_VOUCHER", "totalStock", 1,
                "departmentProgram", "MET-CS", "courseId", "CS763-F26", "voucherBalance", balance));
    }

    protected String createLicense(int seats) throws Exception {
        return createAsset(Map.of("name", "IDE License", "category", "SOFTWARE_LICENSE", "totalStock", seats,
                "departmentProgram", "MET-CS", "labId", "LAB-SEC", "licenseKey", "TEST-KEY-1234-ABCD"));
    }

    /** Creates a ticket as alice (faculty_instructor). */
    protected String createTicket(List<Map<String, Object>> items) throws Exception {
        return createTicketAs(asAlice(), items);
    }

    protected String createTicketAs(RequestPostProcessor who, List<Map<String, Object>> items) throws Exception {
        Map<String, Object> body = Map.of(
                "requesterName", "Prof. Example",
                "requesterRole", "INSTRUCTOR",
                "courseId", "CS763-F26",
                "labId", "LAB-SEC",
                "projectName", "Capstone A",
                "justification", "Hardware for the term project",
                "items", items);
        String response = mockMvc.perform(post("/api/v1/assets/tickets").with(who)
                        .contentType(MediaType.APPLICATION_JSON).content(json(body)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(response, "$.id");
    }

    /** Approves as admin. */
    protected void approve(String ticketId) throws Exception {
        mockMvc.perform(put("/api/v1/assets/tickets/" + ticketId).with(asAdmin())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("status", "APPROVED", "reviewedBy", "IT Director", "reviewNote", "ok"))))
                .andExpect(status().isOk());
    }

    /** Allocates as admin. */
    protected String allocate(String ticketId) throws Exception {
        return mockMvc.perform(post("/api/v1/assets/tickets/" + ticketId + "/allocate").with(asAdmin())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("allocatedBy", "IT Admin"))))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
    }
}
