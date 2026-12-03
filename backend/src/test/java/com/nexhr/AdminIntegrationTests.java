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
        for(String kind:java.util.List.of("attendance","monthly","departments","employee-summary","leaves"))
            api.perform(get("/api/reports/"+kind).header("Authorization",token)).andExpect(status().isOk());
        var recovery=api.perform(post("/api/employees/"+id+"/recovery").header("Authorization",token))
            .andExpect(status().isOk()).andReturn();
        String code=json.readTree(recovery.getResponse().getContentAsString()).get("code").asText();
        String reset=json.writeValueAsString(java.util.Map.of("code",code,"password","replacement password"));
        api.perform(post("/api/auth/reset").contentType("application/json").content(reset)).andExpect(status().isOk());
        api.perform(post("/api/auth/reset").contentType("application/json").content(reset)).andExpect(status().isBadRequest());
        var employeeLogin=api.perform(post("/api/auth/login").contentType("application/json")
            .content(json.writeValueAsString(java.util.Map.of("email","asha@example.test","password","replacement password"))))
            .andExpect(status().isOk()).andReturn();
        String worker="Bearer "+json.readTree(employeeLogin.getResponse().getContentAsString()).get("accessToken").asText();
        api.perform(put("/api/profile").header("Authorization",worker).contentType("application/json").content("{\"phone\":\"01234\"}"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.phone").value("01234"));
        api.perform(get("/api/dashboard/employee").header("Authorization",worker)).andExpect(status().isOk())
            .andExpect(jsonPath("$.profile.email").value("asha@example.test"));
        var submitted=api.perform(post("/api/leaves").header("Authorization",worker).contentType("application/json")
            .content("{\"type\":\"EARNED\",\"startDate\":\"2099-10-02\",\"endDate\":\"2099-10-02\",\"reason\":\"Travel\"}"))
            .andExpect(status().isOk()).andReturn();
        long leaveId=json.readTree(submitted.getResponse().getContentAsString()).get("id").asLong();
        api.perform(put("/api/leaves/"+leaveId+"/reject").header("Authorization",token).contentType("application/json")
            .content("{\"remarks\":\"Schedule conflict\"}")).andExpect(status().isOk()).andExpect(jsonPath("$.status").value("REJECTED"));
        api.perform(get("/api/leaves?status=REJECTED&type=EARNED&employee="+id).header("Authorization",token))
            .andExpect(status().isOk()).andExpect(jsonPath("$.totalElements").value(1));
        api.perform(get("/api/attendance?department=Finance").header("Authorization",token)).andExpect(status().isOk());
        api.perform(delete("/api/employees/"+id).header("Authorization",token)).andExpect(status().isNoContent());
    }
}
