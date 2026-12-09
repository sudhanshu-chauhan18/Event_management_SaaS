package com.addon.eventplatform.event;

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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Verifies Module 3 (event CRUD) AND the critical server-side access control:
 * one organization cannot read or mutate another organization's event.
 */
@SpringBootTest
@AutoConfigureMockMvc
class EventOwnershipTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    ObjectMapper objectMapper;

    private String signup(String email) throws Exception {
        var res = mvc.perform(multipart("/api/auth/signup")
                        .param("name", "Org " + email)
                        .param("email", email)
                        .param("phone", "9876543210")
                        .param("password", "secret123"))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readTree(res.getResponse().getContentAsString()).get("token").asText();
    }

    private Long createEvent(String token, String name) throws Exception {
        var res = mvc.perform(post("/api/events")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"" + name + "\",\"mode\":\"OFFLINE\",\"venue\":\"Hall A\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("DRAFT"))
                .andReturn();
        return objectMapper.readTree(res.getResponse().getContentAsString()).get("id").asLong();
    }

    @Test
    void org_cannot_access_another_orgs_event() throws Exception {
        String tokenA = signup("a@org.com");
        String tokenB = signup("b@org.com");

        Long eventA = createEvent(tokenA, "A's Event");

        // Owner can read it.
        mvc.perform(get("/api/events/" + eventA).header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("A's Event"));

        // Other org gets 404 (existence not leaked).
        mvc.perform(get("/api/events/" + eventA).header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isNotFound());

        // Other org cannot update it.
        mvc.perform(put("/api/events/" + eventA)
                        .header("Authorization", "Bearer " + tokenB)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"hijacked\",\"mode\":\"OFFLINE\"}"))
                .andExpect(status().isNotFound());

        // B's event list is empty (scoped to B).
        mvc.perform(get("/api/events").header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void unauthenticated_cannot_list_events() throws Exception {
        mvc.perform(get("/api/events")).andExpect(status().isUnauthorized());
    }

    @Test
    void owner_can_update_own_event() throws Exception {
        String token = signup("c@org.com");
        Long id = createEvent(token, "Original");
        mvc.perform(put("/api/events/" + id)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Updated\",\"mode\":\"ONLINE\",\"onlineUrl\":\"http://x\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Updated"))
                .andExpect(jsonPath("$.mode").value("ONLINE"));
    }
}
