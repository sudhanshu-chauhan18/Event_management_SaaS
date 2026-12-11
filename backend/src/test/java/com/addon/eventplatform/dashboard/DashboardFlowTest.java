package com.addon.eventplatform.dashboard;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Verifies Module 2 + 9: org dashboard, participant list/search, stats, CSV export, ownership. */
@SpringBootTest
@AutoConfigureMockMvc
class DashboardFlowTest {

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper om;

    private String signup(String email) throws Exception {
        var res = mvc.perform(multipart("/api/auth/signup")
                        .param("name", "Org").param("email", email)
                        .param("phone", "9876543210").param("password", "secret123"))
                .andExpect(status().isCreated()).andReturn();
        return om.readTree(res.getResponse().getContentAsString()).get("token").asText();
    }

    private Long createEvent(String token) throws Exception {
        var res = mvc.perform(post("/api/events").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Dash Fest\",\"mode\":\"OFFLINE\"}"))
                .andExpect(status().isCreated()).andReturn();
        return om.readTree(res.getResponse().getContentAsString()).get("id").asLong();
    }

    private void register(String slug, long ticketId, String name, String email,
                          long nameId, long emailId, long phoneId) throws Exception {
        String answers = "{\"" + nameId + "\":\"" + name + "\",\"" + emailId
                + "\":\"" + email + "\",\"" + phoneId + "\":\"9876543210\"}";
        mvc.perform(post("/api/public/events/" + slug + "/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"ticketCategoryId\":" + ticketId + ",\"answers\":" + answers + "}"))
                .andExpect(status().isOk());
    }

    @Test
    void dashboard_and_management() throws Exception {
        String token = signup("dash@org.com");
        String auth = "Bearer " + token;
        Long eventId = createEvent(token);

        // Seed defaults, publish, read public payload for field + ticket ids.
        mvc.perform(get("/api/events/" + eventId + "/form-fields").header("Authorization", auth)).andExpect(status().isOk());
        mvc.perform(get("/api/events/" + eventId + "/tickets").header("Authorization", auth)).andExpect(status().isOk());
        var pub = mvc.perform(post("/api/events/" + eventId + "/publish").header("Authorization", auth))
                .andExpect(status().isOk()).andReturn();
        JsonNode pubBody = om.readTree(pub.getResponse().getContentAsString());
        String slug = pubBody.get("publicSlug").asText();

        JsonNode payload = om.readTree(
                mvc.perform(get("/api/public/events/" + slug)).andExpect(status().isOk()).andReturn()
                        .getResponse().getContentAsString());
        long nameId = fieldIdByType(payload, "SHORT_TEXT");
        long emailId = fieldIdByType(payload, "EMAIL");
        long phoneId = fieldIdByType(payload, "PHONE");
        long ticketId = payload.get("tickets").get(0).get("id").asLong();

        // Two participants.
        register(slug, ticketId, "Asha Rao", "asha@example.com", nameId, emailId, phoneId);
        register(slug, ticketId, "Bimal Sen", "bimal@example.com", nameId, emailId, phoneId);

        // Org dashboard (Module 2): 1 event, 2 registrations.
        mvc.perform(get("/api/dashboard").header("Authorization", auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalEvents").value(1))
                .andExpect(jsonPath("$.publishedEvents").value(1))
                .andExpect(jsonPath("$.totalRegistrations").value(2))
                .andExpect(jsonPath("$.registrationsByEvent[0].count").value(2))
                .andExpect(jsonPath("$.recentRegistrations.length()").value(2));

        // Participant list (Module 9): both rows.
        mvc.perform(get("/api/events/" + eventId + "/registrations").header("Authorization", auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));

        // Search narrows to one.
        mvc.perform(get("/api/events/" + eventId + "/registrations?q=asha").header("Authorization", auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].participantName").value("Asha Rao"));

        // Filter by ticket id returns both.
        mvc.perform(get("/api/events/" + eventId + "/registrations?ticketId=" + ticketId).header("Authorization", auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));

        // Stats: totals + ticket breakdown.
        mvc.perform(get("/api/events/" + eventId + "/stats").header("Authorization", auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalRegistrations").value(2))
                .andExpect(jsonPath("$.ticketBreakdown[0].count").value(2))
                .andExpect(jsonPath("$.registrationsByDay").isArray());

        // CSV export: contains both participants and the header.
        var csv = mvc.perform(get("/api/events/" + eventId + "/registrations/export").header("Authorization", auth))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("text/csv"))
                .andReturn().getResponse().getContentAsString();
        if (!csv.contains("Registration ID") || !csv.contains("Asha Rao") || !csv.contains("bimal@example.com")) {
            throw new AssertionError("CSV missing expected content: " + csv);
        }
    }

    @Test
    void cross_org_cannot_read_stats() throws Exception {
        String owner = signup("owner-dash@org.com");
        Long eventId = createEvent(owner);
        String stranger = signup("stranger-dash@org.com");

        // Another org gets 404 (never leaks existence) on every per-event endpoint.
        mvc.perform(get("/api/events/" + eventId + "/stats").header("Authorization", "Bearer " + stranger))
                .andExpect(status().isNotFound());
        mvc.perform(get("/api/events/" + eventId + "/registrations").header("Authorization", "Bearer " + stranger))
                .andExpect(status().isNotFound());
        mvc.perform(get("/api/events/" + eventId + "/registrations/export").header("Authorization", "Bearer " + stranger))
                .andExpect(status().isNotFound());
    }

    private long fieldIdByType(JsonNode payload, String type) {
        for (JsonNode f : payload.get("formFields")) {
            if (f.get("fieldType").asText().equals(type)) return f.get("id").asLong();
        }
        throw new AssertionError("No field of type " + type);
    }
}
