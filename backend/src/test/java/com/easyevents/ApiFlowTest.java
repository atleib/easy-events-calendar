package com.easyevents;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = "spring.datasource.url=jdbc:h2:mem:test;DB_CLOSE_DELAY=-1")
class ApiFlowTest {

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;

    @Test
    void registerLoginAndManageEvents() throws Exception {
        String body = mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content("""
                {"username":"amjad","password":"password123","displayName":"Amjad","email":"a@example.com"}"""))
            .andExpect(status().isCreated())
            .andReturn().getResponse().getContentAsString();
        String token = "Bearer " + json.readTree(body).get("token").asText();

        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content("""
                {"username":"amjad","password":"password123","displayName":"Amjad","email":"a@example.com"}"""))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.message").value("User already exists"));

        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"amjad\",\"password\":\"wrong\"}"))
            .andExpect(status().isUnauthorized());

        mvc.perform(get("/api/events")).andExpect(status().isUnauthorized());

        String created = mvc.perform(post("/api/events").header("Authorization", token)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"date\":\"2026-11-20\",\"time\":\"14:30\",\"description\":\"Dentist\",\"notes\":\"\"}"))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.time").value("14:30"))
            .andReturn().getResponse().getContentAsString();
        JsonNode event = json.readTree(created);

        mvc.perform(get("/api/events").param("from", "2026-11-01").param("to", "2026-11-30")
                .header("Authorization", token))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$", hasSize(1)));

        mvc.perform(delete("/api/events/" + event.get("id").asLong()).header("Authorization", token))
            .andExpect(status().isNoContent());
    }
}
