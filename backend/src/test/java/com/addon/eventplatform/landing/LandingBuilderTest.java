package com.addon.eventplatform.landing;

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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Verifies Module 4: landing page builder — defaults, settings, sections, reorder, ownership. */
@SpringBootTest
@AutoConfigureMockMvc
class LandingBuilderTest {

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
    void builder_flow() throws Exception {
        String token = signup("builder@org.com");
        Long eventId = createEvent(token);
        String auth = "Bearer " + token;

        // Get -> auto-creates default page with 7 sections, CLASSIC template.
        var res = mvc.perform(get("/api/events/" + eventId + "/landing").header("Authorization", auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.template").value("CLASSIC"))
                .andExpect(jsonPath("$.sections.length()").value(7))
                .andReturn();
        JsonNode page = om.readTree(res.getResponse().getContentAsString());
        long firstSectionId = page.get("sections").get(0).get("id").asLong();
        long secondSectionId = page.get("sections").get(1).get("id").asLong();

        // Update settings -> MODERN template + color.
        mvc.perform(put("/api/events/" + eventId + "/landing/settings").header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"template\":\"MODERN\",\"primaryColor\":\"#ff0000\",\"heroHeading\":\"Big Fest\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.template").value("MODERN"))
                .andExpect(jsonPath("$.primaryColor").value("#ff0000"))
                .andExpect(jsonPath("$.heroHeading").value("Big Fest"));

        // Add a GALLERY section with JSON content -> 8 sections.
        mvc.perform(post("/api/events/" + eventId + "/landing/sections").header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"sectionType\":\"GALLERY\",\"title\":\"Gallery\",\"content\":{\"images\":[\"/uploads/x.png\"]}}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sections.length()").value(8));

        // Reorder is validated: wrong count -> 400.
        mvc.perform(put("/api/events/" + eventId + "/landing/sections/reorder").header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"sectionIds\":[" + firstSectionId + "]}"))
                .andExpect(status().isBadRequest());

        // Delete a section -> back to 7.
        mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                        .delete("/api/events/" + eventId + "/landing/sections/" + secondSectionId)
                        .header("Authorization", auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sections.length()").value(7));

        // Another org cannot touch this landing page.
        String other = signup("other@org.com");
        mvc.perform(get("/api/events/" + eventId + "/landing").header("Authorization", "Bearer " + other))
                .andExpect(status().isNotFound());
    }
}
