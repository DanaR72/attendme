package com.attendme.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
public abstract class IntegrationTestBase {

    protected static final String ADMIN = "admin@attendme.local";
    protected static final String SARAH = "sarah@attendme.local";
    protected static final String KHALID = "khalid@attendme.local";
    protected static final String STUDENT1 = "student1@attendme.local";
    protected static final String ADMIN_PW = "Admin@1234";
    protected static final String TEACH_PW = "Teach@1234";
    protected static final String STUD_PW = "Stud@1234";
    protected static final long SECTION_1 = 1L;

    @Autowired protected MockMvc mvc;
    @Autowired protected ObjectMapper mapper;

    protected String login(String email, String password) throws Exception {
        String body = mapper.writeValueAsString(Map.of("email", email, "password", password));
        String json = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return mapper.readTree(json).get("token").asText();
    }

    protected static String bearer(String token) {
        return "Bearer " + token;
    }

    protected String json(Object value) throws Exception {
        return mapper.writeValueAsString(value);
    }

    protected JsonNode openSession(String instructorToken, long sectionId) throws Exception {
        String json = mvc.perform(post("/api/sections/" + sectionId + "/sessions")
                        .header("Authorization", bearer(instructorToken))
                        .contentType(MediaType.APPLICATION_JSON).content(json(Map.of("lateAfterMin", 10))))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return mapper.readTree(json);
    }
}
