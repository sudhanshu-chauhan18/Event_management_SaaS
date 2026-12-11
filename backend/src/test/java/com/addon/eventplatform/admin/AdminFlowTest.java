package com.addon.eventplatform.admin;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Verifies Module 10: admin panel — seeded admin, moderation, role gating, deactivation. */
@SpringBootTest
@AutoConfigureMockMvc
class AdminFlowTest {

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper om;

    @Value("${app.admin.email}") String adminEmail;
    @Value("${app.admin.password}") String adminPassword;

    private String token(String json) throws Exception {
        var res = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isOk()).andReturn();
        return om.readTree(res.getResponse().getContentAsString()).get("token").asText();
    }

    private String adminToken() throws Exception {
        return token("{\"email\":\"" + adminEmail + "\",\"password\":\"" + adminPassword + "\"}");
    }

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
                        .content("{\"name\":\"Admin Fest\",\"mode\":\"OFFLINE\"}"))
                .andExpect(status().isCreated()).andReturn();
        return om.readTree(res.getResponse().getContentAsString()).get("id").asLong();
    }

    @Test
    void admin_panel_flow() throws Exception {
        String admin = adminToken();
        String aAuth = "Bearer " + admin;

        String orgToken = signup("tenant-admin@org.com");
        Long eventId = createEvent(orgToken);

        // The seeded admin exists and is an ADMIN.
        mvc.perform(get("/api/auth/me").header("Authorization", aAuth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("ADMIN"));

        // Platform stats include the admin + the new org, and the new event.
        mvc.perform(get("/api/admin/stats").header("Authorization", aAuth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalEvents").value(org.hamcrest.Matchers.greaterThanOrEqualTo(1)))
                .andExpect(jsonPath("$.totalOrganizations").value(org.hamcrest.Matchers.greaterThanOrEqualTo(2)));

        mvc.perform(get("/api/admin/events").header("Authorization", aAuth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.id == " + eventId + ")]").exists());

        // Moderation: take down -> restore.
        mvc.perform(post("/api/admin/events/" + eventId + "/takedown").header("Authorization", aAuth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("TAKEN_DOWN"));
        mvc.perform(post("/api/admin/events/" + eventId + "/restore").header("Authorization", aAuth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DRAFT"));

        // Find the org id from the admin org list, then deactivate it.
        var orgs = om.readTree(mvc.perform(get("/api/admin/organizations").header("Authorization", aAuth))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString());
        long orgId = -1, adminId = -1;
        for (JsonNode o : orgs) {
            if (o.get("email").asText().equals("tenant-admin@org.com")) orgId = o.get("id").asLong();
            if (o.get("role").asText().equals("ADMIN")) adminId = o.get("id").asLong();
        }

        mvc.perform(post("/api/admin/organizations/" + orgId + "/deactivate").header("Authorization", aAuth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.active").value(false));

        // A deactivated org can no longer log in.
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"tenant-admin@org.com\",\"password\":\"secret123\"}"))
                .andExpect(status().isForbidden());

        // Reactivate -> login works again.
        mvc.perform(post("/api/admin/organizations/" + orgId + "/activate").header("Authorization", aAuth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.active").value(true));
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"tenant-admin@org.com\",\"password\":\"secret123\"}"))
                .andExpect(status().isOk());

        // An admin account cannot be deactivated.
        mvc.perform(post("/api/admin/organizations/" + adminId + "/deactivate").header("Authorization", aAuth))
                .andExpect(status().isBadRequest());
    }

    @Test
    void non_admin_is_forbidden() throws Exception {
        String orgToken = signup("not-admin@org.com");
        mvc.perform(get("/api/admin/stats").header("Authorization", "Bearer " + orgToken))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/admin/organizations").header("Authorization", "Bearer " + orgToken))
                .andExpect(status().isForbidden());
    }
}
