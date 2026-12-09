package com.addon.eventplatform.auth;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * End-to-end test of Phase 1: signup -> login -> /me, plus the access-control
 * cases (missing token = 401, duplicate email = 409). Runs on in-memory H2.
 */
@SpringBootTest
@AutoConfigureMockMvc
class AuthFlowTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    ObjectMapper objectMapper;

    @Test
    void signup_login_me_flow_works() throws Exception {
        // --- signup (multipart form, with a fake logo) ---
        var logo = new MockMultipartFile("logo", "logo.png", "image/png", "fakeimg".getBytes());
        MvcResult signupResult = mvc.perform(multipart("/api/auth/signup")
                        .file(logo)
                        .param("name", "Tech Club")
                        .param("email", "club@uni.edu")
                        .param("phone", "9876543210")
                        .param("password", "secret123")
                        .param("description", "We run tech events"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.organization.email").value("club@uni.edu"))
                .andExpect(jsonPath("$.organization.logoUrl").isNotEmpty())
                .andReturn();

        String token = read(signupResult, "$.token");

        // --- /me with the token returns the profile ---
        mvc.perform(get("/api/auth/me").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("club@uni.edu"))
                .andExpect(jsonPath("$.role").value("ORGANIZATION"));

        // --- /me without a token is rejected ---
        mvc.perform(get("/api/auth/me"))
                .andExpect(status().isUnauthorized());

        // --- login with the same credentials works ---
        mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"club@uni.edu","password":"secret123"}"""))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty());

        // --- wrong password -> 401 ---
        mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"club@uni.edu","password":"wrong"}"""))
                .andExpect(status().isUnauthorized());

        // --- duplicate signup -> 409 ---
        mvc.perform(multipart("/api/auth/signup")
                        .param("name", "Dup")
                        .param("email", "club@uni.edu")
                        .param("phone", "9876543210")
                        .param("password", "secret123"))
                .andExpect(status().isConflict());
    }

    @Test
    void signup_validation_rejects_bad_input() throws Exception {
        mvc.perform(multipart("/api/auth/signup")
                        .param("name", "")
                        .param("email", "not-an-email")
                        .param("phone", "123")
                        .param("password", "x"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors").exists());
    }

    private String read(MvcResult result, String jsonPath) throws Exception {
        JsonNode node = objectMapper.readTree(result.getResponse().getContentAsString());
        // simple $.token style reader
        String key = jsonPath.replace("$.", "");
        return node.get(key).asText();
    }
}
