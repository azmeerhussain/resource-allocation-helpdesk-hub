/*
 * ======================================================================================
 * Language / Stack   : Java 21 · Spring Boot 3.3 · Spring Security 6 (OAuth2 resource server) · Spring Data JPA · PostgreSQL 16 · Maven · Docker
 * Tool               : Claude (Anthropic), model claude-opus-5-5, Claude Code-based agentic session
 * Prompt Summary     : "You're a security engineer hardening an existing codebase. Fix the security flaws without
 *                      adding any new features, and keep the API routes and behaviour the same." (student prompt PA3-01,
 *                      verbatim in PA3/.ai_logs/pa3-session-log.md)
 * AI Contribution    : 100% AI generated / 0% human refactored (new in PA3: M5/M3: reservation release, concurrent allocation)
 * Human Modifications: None
 * Verification       : Executed by mvn -B verify (all tests pass); see PA3/secure-codebase/README.md for the test list
 *                      Human review: not reviewed line by line by the student (not a core auth/authorization/encryption file); verified by CI run 46583356581 (mvn -B verify 84/84, Compose smoke test 41/41)
 * Confidence         : Medium
 * ======================================================================================
 */
package edu.bu.cs763.helpdesk;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

/** M5 (state machine) and M3 (race on the last units). */
class StateAndConcurrencyTest extends ApiTestSupport {

    @Test
    void rejectingAnApprovedTicketReleasesTheReservation() throws Exception {
        String laptop = createLaptop(3);
        String ticket = createTicket(List.of(Map.of("assetId", laptop, "quantity", 1)));
        approve(ticket);
        mockMvc.perform(get("/api/v1/assets/" + laptop).with(asAdmin())).andExpect(jsonPath("$.status").value("RESERVED"));

        mockMvc.perform(put("/api/v1/assets/tickets/" + ticket).with(asAdmin()).contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("status", "REJECTED", "reviewNote", "budget cut"))))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/assets/" + laptop).with(asAdmin())).andExpect(jsonPath("$.status").value("AVAILABLE"));
    }

    @Test
    void reservationStaysWhileAnotherApprovedTicketHoldsTheAsset() throws Exception {
        String laptop = createLaptop(3);
        String first = createTicket(List.of(Map.of("assetId", laptop, "quantity", 1)));
        String second = createTicket(List.of(Map.of("assetId", laptop, "quantity", 1)));
        approve(first);
        approve(second);
        mockMvc.perform(put("/api/v1/assets/tickets/" + first).with(asAdmin()).contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("status", "REJECTED")))).andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/assets/" + laptop).with(asAdmin())).andExpect(jsonPath("$.status").value("RESERVED"));
    }

    @Test
    void concurrentAllocationsCannotOverspendTheLastUnit() throws Exception {
        String laptop = createLaptop(1);
        List<String> tickets = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            String t = createTicket(List.of(Map.of("assetId", laptop, "quantity", 1)));
            approve(t);
            tickets.add(t);
        }
        ExecutorService pool = Executors.newFixedThreadPool(tickets.size());
        CountDownLatch go = new CountDownLatch(1);
        List<Future<Integer>> results = new ArrayList<>();
        for (String t : tickets) {
            Callable<Integer> call = () -> {
                go.await();
                return mockMvc.perform(post("/api/v1/assets/tickets/" + t + "/allocate").with(asAdmin()))
                        .andReturn().getResponse().getStatus();
            };
            results.add(pool.submit(call));
        }
        go.countDown();
        int created = 0;
        int conflict = 0;
        for (Future<Integer> f : results) {
            int code = f.get();
            if (code == 201) {
                created++;
            } else if (code == 409) {
                conflict++;
            }
        }
        pool.shutdown();
        Assertions.assertEquals(1, created, "exactly one allocation may take the last unit");
        Assertions.assertEquals(tickets.size() - 1, conflict);
        mockMvc.perform(get("/api/v1/assets/" + laptop).with(asAdmin())).andExpect(jsonPath("$.availableStock").value(0));
        Assertions.assertEquals(1, allocationRepository.count());
    }

    @Test
    void sameTicketCannotBeAllocatedTwiceConcurrently() throws Exception {
        String laptop = createLaptop(5);
        String ticket = createTicket(List.of(Map.of("assetId", laptop, "quantity", 1)));
        approve(ticket);
        ExecutorService pool = Executors.newFixedThreadPool(3);
        CountDownLatch go = new CountDownLatch(1);
        List<Future<Integer>> results = new ArrayList<>();
        for (int i = 0; i < 3; i++) {
            results.add(pool.submit(() -> {
                go.await();
                return mockMvc.perform(post("/api/v1/assets/tickets/" + ticket + "/allocate").with(asAdmin()))
                        .andReturn().getResponse().getStatus();
            }));
        }
        go.countDown();
        long ok = 0;
        for (Future<Integer> f : results) {
            if (f.get() == 201) {
                ok++;
            }
        }
        pool.shutdown();
        Assertions.assertEquals(1, ok);
        mockMvc.perform(get("/api/v1/assets/" + laptop).with(asAdmin())).andExpect(jsonPath("$.availableStock").value(4));
    }
}
