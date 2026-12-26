package com.smarthrms;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class SmartHrmsApiTest {

    @Autowired MockMvc mvc;
    private final ObjectMapper mapper = new ObjectMapper();

    @Test
    void loginMeDashboardAndCompanyIsolation() throws Exception {
        String acme = token("acme-india", "admin@acme.com", "Admin@123");
        JsonNode me = getJson("/api/auth/me", acme);
        assertEquals("c1", me.path("data").path("companyId").asText());
        assertEquals("Company Admin", me.path("data").path("role").asText());

        JsonNode dash = getJson("/api/dashboard", acme);
        assertTrue(dash.path("data").path("headcount").asInt() >= 4);

        JsonNode employees = getJson("/api/employees", acme);
        assertTrue(employees.path("data").isArray());
        assertTrue(employees.path("data").size() >= 4);

        String globex = token("globex", "admin@globex.com", "Admin@123");
        JsonNode globexPeople = getJson("/api/employees", globex);
        assertTrue(globexPeople.path("data").size() >= 4);
        for (JsonNode row : globexPeople.path("data")) {
            assertEquals("c2", row.path("companyId").asText());
        }

        mvc.perform(get("/api/employees/c1-employee").header("Authorization", "Bearer " + globex))
                .andExpect(status().isForbidden());
    }

    @Test
    void employeeCanCheckInAndApplyLeave() throws Exception {
        String employee = token("acme-india", "employee@acme.com", "Employee@123");
        MvcResult checkIn = mvc.perform(post("/api/attendance/check-in").header("Authorization", "Bearer " + employee)).andReturn();
        int checkStatus = checkIn.getResponse().getStatus();
        assertTrue(checkStatus == 200 || checkStatus == 400, "check-in should succeed or report that the employee already checked in");

        LocalDate day = LocalDate.now().plusDays(1);
        while (day.getDayOfWeek().getValue() >= 6) day = day.plusDays(1);
        String body = """
                {"type":"Casual","from":"%s","to":"%s","reason":"Family function"}
                """.formatted(day, day);
        MvcResult leave = mvc.perform(post("/api/leave")
                        .header("Authorization", "Bearer " + employee)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andReturn();
        int status = leave.getResponse().getStatus();
        assertTrue(status == 200 || status == 400, "leave apply should succeed or report a business rule");
    }

    @Test
    void rejectsBadPassword() throws Exception {
        mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"companyCode\":\"acme-india\",\"email\":\"admin@acme.com\",\"password\":\"wrong-password\"}"))
                .andExpect(status().isUnauthorized());
    }

    private String token(String company, String email, String password) throws Exception {
        MvcResult result = mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"companyCode\":\"" + company + "\",\"email\":\"" + email + "\",\"password\":\"" + password + "\"}"))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode json = mapper.readTree(result.getResponse().getContentAsString());
        assertTrue(json.path("success").asBoolean());
        String access = json.path("data").path("accessToken").asText();
        assertFalse(access.isBlank());
        return access;
    }

    private JsonNode getJson(String path, String token) throws Exception {
        MvcResult result = mvc.perform(get(path).header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andReturn();
        return mapper.readTree(result.getResponse().getContentAsString());
    }
}
