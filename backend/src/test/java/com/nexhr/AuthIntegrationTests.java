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
    @Test void rejectsInvalidRegistrationAndUnsignedRequests() throws Exception {
        api.perform(post("/api/auth/register").contentType("application/json").content("{}"))
            .andExpect(status().isBadRequest());
        api.perform(get("/api/dashboard/admin")).andExpect(status().isUnauthorized());
        api.perform(get("/api/auth/me").header("Authorization","Bearer invalid")).andExpect(status().isUnauthorized());
        api.perform(post("/api/auth/login").contentType("application/json")
            .content("{\"email\":\"someone@example.test\",\"password\":\"unrecognized password\"}"))
            .andExpect(status().isUnauthorized());
    }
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
        api.perform(post("/api/attendance/check-out").header("Authorization",bearer)).andExpect(status().isConflict());
        api.perform(post("/api/attendance/check-in").header("Authorization",bearer)).andExpect(status().isOk());
        api.perform(post("/api/attendance/check-in").header("Authorization",bearer)).andExpect(status().isConflict());
        api.perform(post("/api/attendance/check-out").header("Authorization",bearer)).andExpect(status().isOk());
        String leave="""
            {"type":"CASUAL","startDate":"2099-04-05","endDate":"2099-04-06","reason":"Family visit"}
            """;
        var application=api.perform(post("/api/leaves").header("Authorization",bearer)
            .contentType("application/json").content(leave)).andExpect(status().isOk())
            .andExpect(jsonPath("$.days").value(2)).andReturn();
        long leaveId=json.readTree(application.getResponse().getContentAsString()).get("id").asLong();
        api.perform(post("/api/leaves").header("Authorization",bearer).contentType("application/json")
            .content(leave)).andExpect(status().isConflict());
        api.perform(put("/api/leaves/"+leaveId+"/approve").header("Authorization",bearer)
            .contentType("application/json").content("{}")).andExpect(status().isForbidden());
        api.perform(put("/api/leaves/"+leaveId+"/cancel").header("Authorization",bearer))
            .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("CANCELLED"));
        api.perform(post("/api/auth/logout").header("Authorization",bearer)).andExpect(status().isNoContent());
        api.perform(get("/api/auth/me").header("Authorization",bearer)).andExpect(status().isUnauthorized());
    }
}
