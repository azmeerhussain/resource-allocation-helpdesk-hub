/*
 * ======================================================================================
 * Language / Stack   : Java 21 · Spring Boot 3.3 · Spring Security 6 (OAuth2 resource server) · Spring Data JPA · PostgreSQL 16 · Maven · Docker
 * Tool               : Claude (Anthropic), model claude-opus-5-5, Claude Code-based agentic session
 * Prompt Summary     : "You're a security engineer hardening an existing codebase. Fix the security flaws without
 *                      adding any new features, and keep the API routes and behaviour the same." (student prompt PA3-01,
 *                      verbatim in PA3/.ai_logs/pa3-session-log.md)
 * AI Contribution    : 100% AI generated / 0% human refactored (new in PA3: C8/M1/M7/T1: validation, unknown fields, paging, no leaky errors)
 * Human Modifications: None
 * Verification       : Executed by mvn -B verify (all tests pass); see PA3/secure-codebase/README.md for the test list
 *                      Human review: not reviewed line by line by the student (not a core auth/authorization/encryption file); verified by CI run 46583356581 (mvn -B verify 84/84, Compose smoke test 41/41)
 * Confidence         : Medium
 * ======================================================================================
 */
package edu.bu.cs763.helpdesk;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

/** C8 / M1 / M7: bounds, lengths, allowed values and unknown fields on every write endpoint; no leaky errors. */
class InputValidationTest extends ApiTestSupport {

    private void expect400(String method, String url, RequestPostProcessor who, String body) throws Exception {
        var builder = switch (method) {
            case "POST" -> post(url);
            case "PUT" -> put(url);
            default -> throw new IllegalArgumentException(method);
        };
        mockMvc.perform(builder.with(who).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    private String ticketBody(Object quantity, Object voucherAmount, String assetId) throws Exception {
        Map<String, Object> item = new HashMap<>();
        item.put("assetId", assetId);
        item.put("quantity", quantity);
        if (voucherAmount != null) {
            item.put("voucherAmount", voucherAmount);
        }
        return json(Map.of("courseId", "CS763-F26", "items", List.of(item)));
    }

    // ---- M1: negative / zero quantity or voucher amount ----

    @Test
    void negativeOrZeroQuantityAndVoucherAmountAreRejected() throws Exception {
        String laptop = createLaptop(10);
        String voucher = createVoucher(100);
        expect400("POST", "/api/v1/assets/tickets", asAlice(), ticketBody(-5, null, laptop));
        expect400("POST", "/api/v1/assets/tickets", asAlice(), ticketBody(0, null, laptop));
        expect400("POST", "/api/v1/assets/tickets", asAlice(), ticketBody(101, null, laptop));
        expect400("POST", "/api/v1/assets/tickets", asAlice(), ticketBody(1.5, null, laptop));
        expect400("POST", "/api/v1/assets/tickets", asAlice(), ticketBody(1, -50, voucher));
        expect400("POST", "/api/v1/assets/tickets", asAlice(), ticketBody(1, 0, voucher));
        expect400("POST", "/api/v1/assets/tickets", asAlice(), ticketBody(1, 0.001, voucher));

        String ticket = createTicket(List.of(Map.of("assetId", laptop, "quantity", 1)));
        expect400("PUT", "/api/v1/assets/tickets/" + ticket, asAlice(),
                json(Map.of("items", List.of(Map.of("assetId", laptop, "quantity", -5)))));

        // the PA2 exploit: stock must stay at 10
        mockMvc.perform(get("/api/v1/assets/" + laptop).with(asAdmin())).andExpect(jsonPath("$.availableStock").value(10));
    }

    @Test
    void ticketItemListIsBounded() throws Exception {
        String laptop = createLaptop(10);
        List<Map<String, Object>> items = new ArrayList<>();
        for (int i = 0; i < 21; i++) {
            items.add(Map.of("assetId", laptop, "quantity", 1));
        }
        expect400("POST", "/api/v1/assets/tickets", asAlice(), json(Map.of("items", items)));
        expect400("POST", "/api/v1/assets/tickets", asAlice(), json(Map.of("items", List.of())));
        expect400("POST", "/api/v1/assets/tickets", asAlice(), json(Map.of("items", List.of(Map.of("quantity", 1)))));
    }

    // ---- C8: unknown fields, lengths, allowed values ----

    @Test
    void unknownFieldsAreRejectedOnEveryWriteEndpoint() throws Exception {
        String laptop = createLaptop(2);
        String ticket = createTicket(List.of(Map.of("assetId", laptop, "quantity", 1)));
        expect400("POST", "/api/v1/assets", asAdmin(), "{\"name\":\"x\",\"category\":\"LAPTOP\",\"isAdmin\":true}");
        expect400("PUT", "/api/v1/assets/" + laptop, asAdmin(), "{\"createdBySub\":\"mallory\"}");
        expect400("POST", "/api/v1/assets/tickets", asAlice(),
                "{\"requesterSub\":\"bob\",\"items\":[{\"assetId\":\"" + laptop + "\"}]}");
        expect400("PUT", "/api/v1/assets/tickets/" + ticket, asAlice(), "{\"requesterSub\":\"bob\"}");
        expect400("POST", "/api/v1/assets/tickets/" + ticket + "/allocate", asAdmin(), "{\"by\":\"x\"}");
        expect400("POST", "/api/v1/assets/" + laptop + "/return", asAdmin(), "{\"allocationId\":\"x\",\"extra\":1}");
    }

    @Test
    void assetBoundsLengthsAndAllowedValues() throws Exception {
        expect400("POST", "/api/v1/assets", asAdmin(), json(Map.of("category", "LAPTOP")));            // name required
        expect400("POST", "/api/v1/assets", asAdmin(), json(Map.of("name", "x")));                    // category required
        expect400("POST", "/api/v1/assets", asAdmin(), json(Map.of("name", "x", "category", "SPACESHIP")));
        expect400("POST", "/api/v1/assets", asAdmin(), json(Map.of("name", "x".repeat(201), "category", "LAPTOP")));
        expect400("POST", "/api/v1/assets", asAdmin(), json(Map.of("name", "x", "category", "LAPTOP", "totalStock", -1)));
        expect400("POST", "/api/v1/assets", asAdmin(),
                json(Map.of("name", "x", "category", "LAPTOP", "totalStock", 2, "availableStock", 5)));
        expect400("POST", "/api/v1/assets", asAdmin(),
                json(Map.of("name", "x", "category", "CLOUD_VOUCHER", "voucherBalance", -100)));
        expect400("POST", "/api/v1/assets", asAdmin(),
                json(Map.of("name", "x", "category", "LAPTOP", "courseId", "CS763'; DROP TABLE asset;--")));
        expect400("POST", "/api/v1/assets", asAdmin(),
                json(Map.of("name", "line1\nINFO fake log line", "category", "LAPTOP")));
        expect400("POST", "/api/v1/assets", asAdmin(), json(Map.of("name", "x", "category", "LAPTOP",
                "maxCheckoutDays", 0)));
        String laptop = createLaptop(2);
        expect400("PUT", "/api/v1/assets/" + laptop, asAdmin(), json(Map.of("totalStock", 1, "availableStock", 2)));
        expect400("PUT", "/api/v1/assets/" + laptop, asAdmin(), json(Map.of("availableStock", 3)));
    }

    @Test
    void malformedJsonAndBadQueryParamsAre400() throws Exception {
        expect400("POST", "/api/v1/assets", asAdmin(), "{not json");
        mockMvc.perform(get("/api/v1/assets").with(asAdmin()).param("size", "1000")).andExpect(status().isBadRequest());
        mockMvc.perform(get("/api/v1/assets").with(asAdmin()).param("page", "-1")).andExpect(status().isBadRequest());
        mockMvc.perform(get("/api/v1/assets").with(asAdmin()).param("status", "NOPE")).andExpect(status().isBadRequest());
        mockMvc.perform(get("/api/v1/assets").with(asAdmin()).param("q", "x".repeat(101))).andExpect(status().isBadRequest());
        mockMvc.perform(get("/api/v1/assets/not-a-uuid").with(asAdmin())).andExpect(status().isBadRequest());
    }

    // ---- T1: list endpoints are paged ----

    @Test
    void listsArePaged() throws Exception {
        createLaptop(1);
        createLaptop(1);
        createLaptop(1);
        mockMvc.perform(get("/api/v1/assets").with(asAdmin()).param("size", "2"))
                .andExpect(jsonPath("$.length()").value(2));
        mockMvc.perform(get("/api/v1/assets").with(asAdmin()).param("size", "2").param("page", "1"))
                .andExpect(jsonPath("$.length()").value(1));
    }

    // ---- M7: error messages carry no IDs, stock levels or balances ----

    @Test
    void conflictMessagesDoNotLeakIdsOrNumbers() throws Exception {
        String laptop = createLaptop(1);
        String voucher = createVoucher(100);
        String ticket = createTicket(List.of(Map.of("assetId", laptop, "quantity", 3)));
        approve(ticket);
        mockMvc.perform(post("/api/v1/assets/tickets/" + ticket + "/allocate").with(asAdmin()))
                .andExpect(status().isConflict())
                .andExpect(content().string(not(containsString(laptop))))
                .andExpect(jsonPath("$.message").value("Insufficient stock for the requested item"));

        String vTicket = createTicket(List.of(Map.of("assetId", voucher, "quantity", 1, "voucherAmount", 150)));
        approve(vTicket);
        mockMvc.perform(post("/api/v1/assets/tickets/" + vTicket + "/allocate").with(asAdmin()))
                .andExpect(status().isConflict())
                .andExpect(content().string(not(containsString(voucher))))
                .andExpect(content().string(not(containsString("100"))))
                .andExpect(content().string(not(containsString("150"))));

        mockMvc.perform(post("/api/v1/assets/" + voucher + "/return").with(asAdmin()))
                .andExpect(status().isConflict())
                .andExpect(content().string(not(containsString(voucher))));
    }
}
