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

@SpringBootTest(properties={"ADMIN_EMAIL=admin@example.test","ADMIN_PASSWORD=integration-test-only"})
@AutoConfigureMockMvc
@Transactional
class AdminIntegrationTests {
    @Autowired MockMvc api;
    @Autowired ObjectMapper json;
    @Test void administratorCanManageDirectoryAndReadReports() throws Exception {
        var result=api.perform(post("/api/auth/login").contentType("application/json")
            .content("{\"email\":\"admin@example.test\",\"password\":\"integration-test-only\"}"))
            .andExpect(status().isOk()).andReturn();
        String token="Bearer "+json.readTree(result.getResponse().getContentAsString()).get("accessToken").asText();
        String employee="""
            {"firstName":"Asha","lastName":"Roy","email":"asha@example.test","department":"Finance",
             "jobTitle":"Analyst","joiningDate":"2026-01-01","employmentStatus":"ACTIVE","role":"EMPLOYEE","password":"test employee password"}
            """;
        var saved=api.perform(post("/api/employees").header("Authorization",token).contentType("application/json")
            .content(employee)).andExpect(status().isCreated()).andReturn();
        long id=json.readTree(saved.getResponse().getContentAsString()).get("id").asLong();
        api.perform(get("/api/employees?q=asha&department=Finance").header("Authorization",token))
            .andExpect(status().isOk()).andExpect(jsonPath("$.totalElements").value(1));
        api.perform(put("/api/employees/"+id).header("Authorization",token).contentType("application/json")
            .content(employee.replace("Analyst","Lead"))).andExpect(status().isOk()).andExpect(jsonPath("$.jobTitle").value("Lead"));
        api.perform(get("/api/dashboard/admin").header("Authorization",token)).andExpect(status().isOk());
        api.perform(get("/api/reports/employees?department=Finance").header("Authorization",token))
            .andExpect(status().isOk()).andExpect(jsonPath("$[0].email").value("asha@example.test"));
        api.perform(delete("/api/employees/"+id).header("Authorization",token)).andExpect(status().isNoContent());
    }
}
