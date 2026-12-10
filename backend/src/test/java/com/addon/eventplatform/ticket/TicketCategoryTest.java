package com.addon.eventplatform.ticket;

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

/** Verifies Module 6: ticket categories — default seed, add free/paid, capacity, validation, ownership. */
@SpringBootTest
@AutoConfigureMockMvc
class TicketCategoryTest {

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
                        .content("{\"name\":\"Fest\",\"mode\":\"OFFLINE\"}"))
                .andExpect(status().isCreated()).andReturn();
        return om.readTree(res.getResponse().getContentAsString()).get("id").asLong();
    }

    @Test
    void ticket_flow() throws Exception {
        String token = signup("tickets@org.com");
        Long eventId = createEvent(token);
        String auth = "Bearer " + token;
        String base = "/api/events/" + eventId + "/tickets";

        // GET -> seeds one free, unlimited "General Admission".
        mvc.perform(get(base).header("Authorization", auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].name").value("General Admission"))
                .andExpect(jsonPath("$[0].free").value(true))
                .andExpect(jsonPath("$[0].capacity").isEmpty())
                .andExpect(jsonPath("$[0].soldOut").value(false));

        // Add a paid VIP ticket with capacity 100 -> computed available 100.
        var added = mvc.perform(post(base).header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"VIP\",\"price\":1499.00,\"capacity\":100}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.free").value(false))
                .andExpect(jsonPath("$.available").value(100))
                .andReturn();
        long vipId = om.readTree(added.getResponse().getContentAsString()).get("id").asLong();

        // Negative price -> 400.
        mvc.perform(post(base).header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Bad\",\"price\":-5}"))
                .andExpect(status().isBadRequest());

        // Capacity below 1 -> 400.
        mvc.perform(post(base).header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Zero\",\"capacity\":0}"))
                .andExpect(status().isBadRequest());

        // Update VIP capacity -> 50.
        mvc.perform(put(base + "/" + vipId).header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"VIP\",\"price\":1499.00,\"capacity\":50}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.capacity").value(50));

        // Delete VIP (nothing sold) -> ok, back to 1.
        mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                        .delete(base + "/" + vipId).header("Authorization", auth))
                .andExpect(status().isOk());
        mvc.perform(get(base).header("Authorization", auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));

        // Another org cannot see or manage this event's tickets.
        String other = signup("other-tickets@org.com");
        mvc.perform(get(base).header("Authorization", "Bearer " + other))
                .andExpect(status().isNotFound());
    }
}
