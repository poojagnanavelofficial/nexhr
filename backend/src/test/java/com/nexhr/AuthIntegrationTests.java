package com.nexhr;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AuthIntegrationTests {
    @Autowired MockMvc api;
    @Autowired ObjectMapper json;
    @Test void employeeRegistrationLoginAndRevocation() throws Exception {
        String credentials="""
            {"firstName":"Test","lastName":"Employee","email":"employee@example.test",
             "password":"test account password","role":"ADMIN"}
            """;
        api.perform(post("/api/auth/register").contentType("application/json").content(credentials))
            .andExpect(status().isCreated()).andExpect(jsonPath("$.role").value("EMPLOYEE"));
        var result=api.perform(post("/api/auth/login").contentType("application/json").content(credentials))
            .andExpect(status().isOk()).andReturn();
        String bearer="Bearer "+json.readTree(result.getResponse().getContentAsString()).get("accessToken").asText();
        api.perform(get("/api/auth/me").header("Authorization",bearer)).andExpect(status().isOk());
        api.perform(get("/api/employees").header("Authorization",bearer)).andExpect(status().isForbidden());
        api.perform(post("/api/auth/logout").header("Authorization",bearer)).andExpect(status().isNoContent());
        api.perform(get("/api/auth/me").header("Authorization",bearer)).andExpect(status().isUnauthorized());
    }
}
