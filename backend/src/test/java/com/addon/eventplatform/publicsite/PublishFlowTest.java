package com.addon.eventplatform.publicsite;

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
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Verifies Module 7: publishing & the anonymous public page by slug. */
@SpringBootTest
@AutoConfigureMockMvc
class PublishFlowTest {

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
                        .content("{\"name\":\"Tech Fest 2026\",\"mode\":\"OFFLINE\",\"venue\":\"Main Hall\"}"))
                .andExpect(status().isCreated()).andReturn();
        return om.readTree(res.getResponse().getContentAsString()).get("id").asLong();
    }

    @Test
    void publish_then_public_access() throws Exception {
        String token = signup("publish@org.com");
        Long eventId = createEvent(token);
        String auth = "Bearer " + token;

        // Seed landing, a ticket and form fields so the public payload is complete.
        mvc.perform(get("/api/events/" + eventId + "/landing").header("Authorization", auth))
                .andExpect(status().isOk());
        mvc.perform(get("/api/events/" + eventId + "/tickets").header("Authorization", auth))
                .andExpect(status().isOk());
        mvc.perform(get("/api/events/" + eventId + "/form-fields").header("Authorization", auth))
                .andExpect(status().isOk());

        // Before publishing there is no slug, and guessing one 404s.
        mvc.perform(get("/api/public/events/does-not-exist"))
                .andExpect(status().isNotFound());

        // Publish -> get a slug and PUBLISHED status.
        var pub = mvc.perform(post("/api/events/" + eventId + "/publish").header("Authorization", auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PUBLISHED"))
                .andExpect(jsonPath("$.publicSlug").isNotEmpty())
                .andExpect(jsonPath("$.publishedAt").isNotEmpty())
                .andReturn();
        String slug = om.readTree(pub.getResponse().getContentAsString()).get("publicSlug").asText();

        // The public page is now reachable with NO auth and carries the assembled payload.
        mvc.perform(get("/api/public/events/" + slug))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.event.name").value("Tech Fest 2026"))
                .andExpect(jsonPath("$.event.venue").value("Main Hall"))
                .andExpect(jsonPath("$.landing").isNotEmpty())
                .andExpect(jsonPath("$.tickets.length()").value(1))
                .andExpect(jsonPath("$.formFields.length()").value(3))
                // owner-only fields must NOT leak into the public payload
                .andExpect(jsonPath("$.event.status").doesNotExist())
                .andExpect(jsonPath("$.event.organizationId").doesNotExist());

        // Unpublish -> the same slug 404s again (link goes private).
        mvc.perform(post("/api/events/" + eventId + "/unpublish").header("Authorization", auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DRAFT"));
        mvc.perform(get("/api/public/events/" + slug))
                .andExpect(status().isNotFound());

        // Another org cannot publish this event.
        String other = signup("other-pub@org.com");
        mvc.perform(post("/api/events/" + eventId + "/publish").header("Authorization", "Bearer " + other))
                .andExpect(status().isNotFound());
    }
}
