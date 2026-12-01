/*
 * ======================================================================================
 * Language / Stack   : Java 21 · Spring Boot 3.3 · Spring Security 6 (OAuth2 resource server) · Spring Data JPA · PostgreSQL 16 · Maven · Docker
 * Tool               : Claude (Anthropic), model claude-opus-5-5, Claude Code-based agentic session
 * Prompt Summary     : "You're a security engineer hardening an existing codebase. Fix the security flaws without
 *                      adding any new features, and keep the API routes and behaviour the same." (student prompt PA3-01,
 *                      verbatim in PA3/.ai_logs/pa3-session-log.md)
 * AI Contribution    : 100% AI generated / 0% human refactored (new in PA3: O4/C3/C4/C5/M2/M6: roles, row-level 404, token identity)
 * Human Modifications: None
 * Verification       : Executed by mvn -B verify (all tests pass); see PA3/secure-codebase/README.md for the test list
 *                      Human review: not reviewed line by line by the student (not a core auth/authorization/encryption file); verified by CI run 46583356581 (mvn -B verify 84/84, Compose smoke test 41/41)
 * Confidence         : Medium
 * ======================================================================================
 */
package edu.bu.cs763.helpdesk;

import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.nullValue;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

/**
 * O4 / C3 / C4 / C5 / M2 / M6: role rules on every endpoint, row-level checks with 404 for records the caller may
 * not see, and identities taken from the token instead of the request body.
 */
class AuthorizationTest extends ApiTestSupport {

    // ---- O4: a different user's token is refused on someone else's record ----

    @Test
    void otherUsersTokenCannotReadUpdateOrDeleteAliceTicket() throws Exception {
        String laptop = createLaptop(3);
        String ticket = createTicket(List.of(Map.of("assetId", laptop, "quantity", 1)));

        // bob is a valid faculty_instructor, but the ticket is alice's: 404, as if it did not exist (C5)
        mockMvc.perform(get("/api/v1/assets/tickets/" + ticket).with(asBob()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Resource not found"));
        mockMvc.perform(put("/api/v1/assets/tickets/" + ticket).with(asBob())
                        .contentType(MediaType.APPLICATION_JSON).content(json(Map.of("justification", "mine now"))))
                .andExpect(status().isNotFound());
        mockMvc.perform(delete("/api/v1/assets/tickets/" + ticket).with(asBob()))
                .andExpect(status().isNotFound());

        // a random ID gives exactly the same answer, so bob learns nothing
        mockMvc.perform(get("/api/v1/assets/tickets/" + UUID.randomUUID()).with(asBob()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Resource not found"));

        // alice's ticket is untouched and still hers
        mockMvc.perform(get("/api/v1/assets/tickets/" + ticket).with(asAlice()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ticket.justification").value("Hardware for the term project"));
    }

    @Test
    void mockIssuerValidOtherUserTokenIsRefusedOnAliceRecord() throws Exception {
        String laptop = createLaptop(3);
        String ticket = createTicket(List.of(Map.of("assetId", laptop, "quantity", 1)));
        // the issuer's valid_other_user case: a valid token for bob with the default "user" role
        String otherUser = TestTokens.negativeCases(TestTokens.ALICE, TestTokens.BOB).get("valid_other_user").token();
        mockMvc.perform(get("/api/v1/assets/tickets/" + ticket).with(bearer(otherUser)))
                .andExpect(status().isForbidden());
        // same user with the faculty role: 404 (row-level)
        mockMvc.perform(get("/api/v1/assets/tickets/" + ticket).with(bearer(TestTokens.issue(TestTokens.BOB,
                        "faculty_instructor"))))
                .andExpect(status().isNotFound());
    }

    @Test
    void ticketListOnlyShowsTheCallersOwnTicketsButAdminSeesAll() throws Exception {
        String laptop = createLaptop(5);
        String aliceTicket = createTicket(List.of(Map.of("assetId", laptop, "quantity", 1)));
        String bobTicket = createTicketAs(asBob(), List.of(Map.of("assetId", laptop, "quantity", 1)));

        mockMvc.perform(get("/api/v1/assets/tickets").with(asAlice()))
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(aliceTicket));
        mockMvc.perform(get("/api/v1/assets/tickets").with(asBob()))
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(bobTicket));
        // bob filtering for alice's course still only sees his own rows
        mockMvc.perform(get("/api/v1/assets/tickets").with(asBob()).param("assetId", laptop))
                .andExpect(jsonPath("$", hasSize(1)));
        mockMvc.perform(get("/api/v1/assets/tickets").with(asAdmin()))
                .andExpect(jsonPath("$", hasSize(2)));
    }

    // ---- C4: role checks ----

    @Test
    void facultyCannotApproveRejectOrAllocateEvenTheirOwnTicket() throws Exception {
        String laptop = createLaptop(3);
        String ticket = createTicket(List.of(Map.of("assetId", laptop, "quantity", 1)));

        mockMvc.perform(put("/api/v1/assets/tickets/" + ticket).with(asAlice())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("status", "APPROVED", "reviewedBy", "IT Director"))))
                .andExpect(status().isForbidden());
        mockMvc.perform(put("/api/v1/assets/tickets/" + ticket).with(asAlice())
                        .contentType(MediaType.APPLICATION_JSON).content(json(Map.of("status", "REJECTED"))))
                .andExpect(status().isForbidden());
        approve(ticket);
        mockMvc.perform(post("/api/v1/assets/tickets/" + ticket + "/allocate").with(asAlice()))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/v1/assets/tickets/" + ticket).with(asAlice()))
                .andExpect(jsonPath("$.ticket.status").value("APPROVED"));
    }

    @Test
    void onlyAdminManagesAssetsAndReturns() throws Exception {
        String laptop = createLaptop(1);
        Map<String, Object> body = Map.of("name", "X", "category", "LAPTOP");
        mockMvc.perform(post("/api/v1/assets").with(asAlice())
                        .contentType(MediaType.APPLICATION_JSON).content(json(body)))
                .andExpect(status().isForbidden());
        mockMvc.perform(put("/api/v1/assets/" + laptop).with(asAlice())
                        .contentType(MediaType.APPLICATION_JSON).content(json(Map.of("totalStock", 99))))
                .andExpect(status().isForbidden());
        mockMvc.perform(delete("/api/v1/assets/" + laptop).with(asAlice())).andExpect(status().isForbidden());
        mockMvc.perform(post("/api/v1/assets/" + laptop + "/return").with(asAlice())).andExpect(status().isForbidden());
        // any logged-in user can still read and search the catalog
        mockMvc.perform(get("/api/v1/assets/" + laptop).with(asAlice())).andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/assets").with(asBob())).andExpect(jsonPath("$", hasSize(1)));
    }

    @Test
    void adminCannotSubmitEditOrDeleteTickets() throws Exception {
        String laptop = createLaptop(2);
        mockMvc.perform(post("/api/v1/assets/tickets").with(asAdmin()).contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("courseId", "CS763-F26", "items", List.of(Map.of("assetId", laptop))))))
                .andExpect(status().isForbidden());
        String ticket = createTicket(List.of(Map.of("assetId", laptop, "quantity", 1)));
        mockMvc.perform(put("/api/v1/assets/tickets/" + ticket).with(asAdmin())
                        .contentType(MediaType.APPLICATION_JSON).content(json(Map.of("justification", "x"))))
                .andExpect(status().isForbidden());
        mockMvc.perform(delete("/api/v1/assets/tickets/" + ticket).with(asAdmin())).andExpect(status().isForbidden());
    }

    @Test
    void userWithBothRolesCannotApproveOrAllocateTheirOwnTicket() throws Exception {
        String both = TestTokens.issue("erin", "faculty_instructor", "admin");
        String laptop = createLaptop(2);
        String ticket = createTicketAs(bearer(both), List.of(Map.of("assetId", laptop, "quantity", 1)));
        mockMvc.perform(put("/api/v1/assets/tickets/" + ticket).with(bearer(both))
                        .contentType(MediaType.APPLICATION_JSON).content(json(Map.of("status", "APPROVED"))))
                .andExpect(status().isForbidden());
        approve(ticket); // a different admin may approve
        mockMvc.perform(post("/api/v1/assets/tickets/" + ticket + "/allocate").with(bearer(both)))
                .andExpect(status().isForbidden());
    }

    // ---- C3 / M6: identity from the token, never from the body; history is append-only ----

    @Test
    void ownerReviewerAllocatorAndAuditActorComeFromTheToken() throws Exception {
        String laptop = createLaptop(2);
        String response = mockMvc.perform(post("/api/v1/assets/tickets").with(asAlice())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("requesterName", "Prof. Example", "requesterRole", "admin",
                                "courseId", "CS763-F26", "items", List.of(Map.of("assetId", laptop))))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.requesterRole").value("faculty_instructor"))
                .andReturn().getResponse().getContentAsString();
        String ticket = JsonPath.read(response, "$.id");
        Assertions.assertEquals(TestTokens.ALICE,
                ticketRepository.findById(UUID.fromString(ticket)).orElseThrow().getRequesterSub());

        mockMvc.perform(put("/api/v1/assets/tickets/" + ticket).with(asAdmin())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("status", "APPROVED", "reviewedBy", "Somebody Else"))))
                .andExpect(jsonPath("$.reviewedBy").value(TestTokens.ADMIN));
        mockMvc.perform(post("/api/v1/assets/tickets/" + ticket + "/allocate").with(asAdmin())
                        .contentType(MediaType.APPLICATION_JSON).content(json(Map.of("allocatedBy", "Fake Admin"))))
                .andExpect(status().isCreated());
        mockMvc.perform(get("/api/v1/assets/tickets/" + ticket).with(asAlice()))
                .andExpect(jsonPath("$.ticket.allocatedBy").value(TestTokens.ADMIN))
                .andExpect(jsonPath("$.history[0].actor").value(TestTokens.ALICE))
                .andExpect(jsonPath("$.history[1].actor").value(TestTokens.ADMIN))
                .andExpect(jsonPath("$.history[2].actor").value(TestTokens.ADMIN));
    }

    @Test
    void deletingATicketKeepsItsAuditHistory() throws Exception {
        String laptop = createLaptop(2);
        String ticket = createTicket(List.of(Map.of("assetId", laptop, "quantity", 1)));
        mockMvc.perform(delete("/api/v1/assets/tickets/" + ticket).with(asAlice())).andExpect(status().isNoContent());
        var history = ticketEventRepository.findByTicketIdOrderByOccurredAtAsc(UUID.fromString(ticket));
        Assertions.assertEquals(2, history.size());
        Assertions.assertEquals("DELETED", history.get(1).getToStatus());
        Assertions.assertEquals(TestTokens.ALICE, history.get(1).getActor());
    }

    // ---- C5: allocations are filtered to linked courses/labs; keys only for admin and the requester ----

    @Test
    void allocationsAreScopedToLinkedCoursesAndLabsAndKeysToTheRequester() throws Exception {
        String license = createLicense(5);
        String ticket = createTicket(List.of(Map.of("assetId", license, "quantity", 1)));
        approve(ticket);
        allocate(ticket);

        // alice (requester, linked to CS763-F26 and LAB-SEC) sees it with the decrypted seat key
        mockMvc.perform(get("/api/v1/assets/allocations").with(asAlice()))
                .andExpect(jsonPath("$.activeAllocations").value(1))
                .andExpect(jsonPath("$.allocations[0].issuedToken", startsWith("LIC-")))
                .andExpect(jsonPath("$.assignedSoftwareKeys", hasSize(1)));
        // carol co-advises LAB-SEC: sees the allocation row, but not the key
        mockMvc.perform(get("/api/v1/assets/allocations").with(bearer(TestTokens.carol())))
                .andExpect(jsonPath("$.activeAllocations").value(1))
                .andExpect(jsonPath("$.allocations[0].issuedToken").value(nullValue()))
                .andExpect(jsonPath("$.assignedSoftwareKeys", hasSize(0)));
        // bob is not linked to CS763-F26 / LAB-SEC: nothing, even when he asks for that course explicitly
        mockMvc.perform(get("/api/v1/assets/allocations").with(asBob()).param("courseId", "CS763-F26"))
                .andExpect(jsonPath("$.activeAllocations").value(0))
                .andExpect(jsonPath("$.allocations", hasSize(0)))
                .andExpect(jsonPath("$.assignedSoftwareKeys", hasSize(0)));
        // admin sees everything, with keys
        mockMvc.perform(get("/api/v1/assets/allocations").with(asAdmin()))
                .andExpect(jsonPath("$.activeAllocations").value(1))
                .andExpect(jsonPath("$.assignedSoftwareKeys", everyItem(startsWith("LIC-"))));
    }

    @Test
    void poolLicenseKeyIsOnlyShownToAdmin() throws Exception {
        String license = createLicense(5);
        mockMvc.perform(get("/api/v1/assets/" + license).with(asAdmin()))
                .andExpect(jsonPath("$.licenseKey").value("TEST-KEY-1234-ABCD"));
        mockMvc.perform(get("/api/v1/assets/" + license).with(asAlice()))
                .andExpect(jsonPath("$.licenseKey").value(nullValue()));
        mockMvc.perform(get("/api/v1/assets").with(bearer(TestTokens.plainUser())))
                .andExpect(jsonPath("$[0].licenseKey", is(nullValue())));
    }
}
