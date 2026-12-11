package com.addon.eventplatform.registration;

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
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Verifies Module 8: participant registration — validation, capacity, confirmation, QR, closing. */
@SpringBootTest
@AutoConfigureMockMvc
class RegistrationFlowTest {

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
                        .content("{\"name\":\"Reg Fest\",\"mode\":\"OFFLINE\"}"))
                .andExpect(status().isCreated()).andReturn();
        return om.readTree(res.getResponse().getContentAsString()).get("id").asLong();
    }

    @Test
    void register_flow() throws Exception {
        String token = signup("reg@org.com");
        Long eventId = createEvent(token);
        String auth = "Bearer " + token;

        // Seed form + tickets, then publish.
        mvc.perform(get("/api/events/" + eventId + "/form-fields").header("Authorization", auth))
                .andExpect(status().isOk());
        mvc.perform(get("/api/events/" + eventId + "/tickets").header("Authorization", auth))
                .andExpect(status().isOk());
        var pub = mvc.perform(post("/api/events/" + eventId + "/publish").header("Authorization", auth))
                .andExpect(status().isOk()).andReturn();
        String slug = om.readTree(pub.getResponse().getContentAsString()).get("publicSlug").asText();

        // Read the public payload for field ids + ticket id (registrationOpen should be true).
        var pubGet = mvc.perform(get("/api/public/events/" + slug))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.registrationOpen").value(true))
                .andReturn();
        JsonNode payload = om.readTree(pubGet.getResponse().getContentAsString());
        long nameId = fieldIdByType(payload, "SHORT_TEXT");
        long emailId = fieldIdByType(payload, "EMAIL");
        long phoneId = fieldIdByType(payload, "PHONE");
        long ticketId = payload.get("tickets").get(0).get("id").asLong();

        String answers = "{\"" + nameId + "\":\"Asha Rao\",\"" + emailId
                + "\":\"asha@example.com\",\"" + phoneId + "\":\"9876543210\"}";

        // Happy path: register -> 200 with a code + QR url.
        var reg = mvc.perform(post("/api/public/events/" + slug + "/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"ticketCategoryId\":" + ticketId + ",\"answers\":" + answers + "}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.registrationCode").isNotEmpty())
                .andExpect(jsonPath("$.participantName").value("Asha Rao"))
                .andExpect(jsonPath("$.qrUrl").isNotEmpty())
                .andReturn();
        String code = om.readTree(reg.getResponse().getContentAsString()).get("registrationCode").asText();

        // Confirmation lookup + QR image both resolve.
        mvc.perform(get("/api/public/registrations/" + code))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.registrationCode").value(code));
        mvc.perform(get("/api/public/registrations/" + code + "/qr"))
                .andExpect(status().isOk())
                .andExpect(result -> {
                    byte[] body = result.getResponse().getContentAsByteArray();
                    if (body.length < 100) throw new AssertionError("QR png too small");
                });

        // Missing a required field -> 400 (server-side validation).
        mvc.perform(post("/api/public/events/" + slug + "/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"ticketCategoryId\":" + ticketId + ",\"answers\":{\"" + nameId + "\":\"No Email\"}}"))
                .andExpect(status().isBadRequest());

        // Invalid email format -> 400.
        String badEmail = "{\"" + nameId + "\":\"X\",\"" + emailId + "\":\"not-an-email\",\"" + phoneId + "\":\"9876543210\"}";
        mvc.perform(post("/api/public/events/" + slug + "/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"ticketCategoryId\":" + ticketId + ",\"answers\":" + badEmail + "}"))
                .andExpect(status().isBadRequest());

        // Capacity: add a VIP with capacity 1; second registration is rejected.
        var vip = mvc.perform(post("/api/events/" + eventId + "/tickets").header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"VIP\",\"price\":500,\"capacity\":1}"))
                .andExpect(status().isOk()).andReturn();
        long vipId = om.readTree(vip.getResponse().getContentAsString()).get("id").asLong();

        mvc.perform(post("/api/public/events/" + slug + "/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"ticketCategoryId\":" + vipId + ",\"answers\":" + answers + "}"))
                .andExpect(status().isOk());
        mvc.perform(post("/api/public/events/" + slug + "/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"ticketCategoryId\":" + vipId + ",\"answers\":" + answers + "}"))
                .andExpect(status().isBadRequest());

        // Close registrations: the page is still public but registering is rejected.
        mvc.perform(post("/api/events/" + eventId + "/close").header("Authorization", auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CLOSED"));
        mvc.perform(get("/api/public/events/" + slug))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.registrationOpen").value(false));
        mvc.perform(post("/api/public/events/" + slug + "/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"ticketCategoryId\":" + ticketId + ",\"answers\":" + answers + "}"))
                .andExpect(status().isBadRequest());
    }

    private long fieldIdByType(JsonNode payload, String type) {
        for (JsonNode f : payload.get("formFields")) {
            if (f.get("fieldType").asText().equals(type)) return f.get("id").asLong();
        }
        throw new AssertionError("No field of type " + type);
    }
}
