package com.addon.eventplatform.form;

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

/** Verifies Module 5: registration form builder — defaults, add/validate, reorder, delete, ownership. */
@SpringBootTest
@AutoConfigureMockMvc
class FormBuilderTest {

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
    void form_builder_flow() throws Exception {
        String token = signup("form@org.com");
        Long eventId = createEvent(token);
        String auth = "Bearer " + token;
        String base = "/api/events/" + eventId + "/form-fields";

        // GET -> seeds 3 default fields (Full Name, Email, Phone).
        var res = mvc.perform(get(base).header("Authorization", auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3))
                .andExpect(jsonPath("$[0].label").value("Full Name"))
                .andExpect(jsonPath("$[1].fieldType").value("EMAIL"))
                .andReturn();
        JsonNode fields = om.readTree(res.getResponse().getContentAsString());
        long nameId = fields.get(0).get("id").asLong();
        long emailId = fields.get(1).get("id").asLong();
        long phoneId = fields.get(2).get("id").asLong();

        // Add a DROPDOWN field with options -> 4th field.
        var added = mvc.perform(post(base).header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"label\":\"T-Shirt Size\",\"fieldType\":\"DROPDOWN\","
                                + "\"required\":true,\"options\":[\"S\",\"M\",\"L\"]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fieldType").value("DROPDOWN"))
                .andExpect(jsonPath("$.options.length()").value(3))
                .andReturn();
        long sizeId = om.readTree(added.getResponse().getContentAsString()).get("id").asLong();

        // A choice field with no options -> 400.
        mvc.perform(post(base).header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"label\":\"Bad\",\"fieldType\":\"RADIO\"}"))
                .andExpect(status().isBadRequest());

        // Reorder with wrong count -> 400.
        mvc.perform(put(base + "/reorder").header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fieldIds\":[" + nameId + "]}"))
                .andExpect(status().isBadRequest());

        // Valid reorder -> dropdown now first.
        mvc.perform(put(base + "/reorder").header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fieldIds\":[" + sizeId + "," + nameId + ","
                                + emailId + "," + phoneId + "]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(sizeId))
                .andExpect(jsonPath("$[0].sortOrder").value(0));

        // Delete the phone field -> back to 3.
        mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                        .delete(base + "/" + phoneId).header("Authorization", auth))
                .andExpect(status().isOk());
        mvc.perform(get(base).header("Authorization", auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3));

        // Another org cannot see or edit this event's form.
        String other = signup("other-form@org.com");
        mvc.perform(get(base).header("Authorization", "Bearer " + other))
                .andExpect(status().isNotFound());
    }
}
