package com.helvetiaguard.integration;

import com.helvetiaguard.account.Account;
import com.helvetiaguard.alert.Alert;
import com.helvetiaguard.customer.Customer;
import com.helvetiaguard.transaction.FinancialTransaction;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@Testcontainers(disabledWithoutDocker = true)
class FullFlowIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine")
        .withDatabaseName("helvetiaguard_test")
        .withUsername("test")
        .withPassword("test");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired
    private MockMvc mockMvc;

    @Test
    void fullFlow_registerLoginTransactAndVerifyAlertAndAudit() throws Exception {
        // 1. Register
        String registerBody = """
            {"email":"analyst@helvetia.com","password":"SecurePass1","role":"ANALYST"}
            """;
        MvcResult registerResult = mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(registerBody))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.token").isNotEmpty())
            .andReturn();

        String token = extractField(registerResult, "token");

        // 2. Login
        String loginBody = """
            {"email":"analyst@helvetia.com","password":"SecurePass1"}
            """;
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(loginBody))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.token").isNotEmpty());

        // 3. Wrong password returns 401
        String badLoginBody = """
            {"email":"analyst@helvetia.com","password":"WrongPassword"}
            """;
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(badLoginBody))
            .andExpect(status().isUnauthorized());

        // 4. Create customer
        String customerBody = """
            {"externalReference":"EXT-001","fullName":"Hans Müller","country":"CH","riskProfile":"HIGH"}
            """;
        MvcResult customerResult = mockMvc.perform(post("/api/customers")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(customerBody))
            .andExpect(status().isCreated())
            .andReturn();

        String customerId = extractField(customerResult, "id");

        // 5. Create account
        String accountBody = String.format("""
            {"customerId":%s,"ibanLikeReference":"CH56044305260000000987","currency":"CHF","initialBalance":100000}
            """, customerId);
        MvcResult accountResult = mockMvc.perform(post("/api/accounts")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(accountBody))
            .andExpect(status().isCreated())
            .andReturn();

        String accountId = extractField(accountResult, "id");

        // 6. Create high-risk transaction (should trigger alert)
        String txBody = String.format("""
            {"accountId":%s,"type":"OUTGOING","amount":250000,"currency":"CHF",
             "destinationCountry":"IR","counterpartyName":"Unknown Corp",
             "channel":"TRANSFER","description":"Consulting fees"}
            """, accountId);
        MvcResult txResult = mockMvc.perform(post("/api/transactions")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(txBody))
            .andExpect(status().isCreated())
            .andReturn();

        String txId = extractField(txResult, "id");

        // 7. Verify risk assessment was created
        mockMvc.perform(get("/api/risk/assessments")
                .header("Authorization", "Bearer " + token))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].level").value("CRITICAL"));

        // 8. Verify alert was created
        MvcResult alertsResult = mockMvc.perform(get("/api/alerts")
                .header("Authorization", "Bearer " + token))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].status").value("OPEN"))
            .andReturn();

        String alertId = extractAlertId(alertsResult);

        // 9. Update alert status
        String patchBody = """
            {"status":"IN_REVIEW","reason":"Under investigation","assignedTo":"analyst@helvetia.com"}
            """;
        mockMvc.perform(patch("/api/alerts/" + alertId + "/status")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(patchBody))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("IN_REVIEW"));

        // 10. Verify audit log entries exist
        mockMvc.perform(get("/api/audit")
                .header("Authorization", "Bearer " + token))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$.length()").value(org.hamcrest.Matchers.greaterThan(0)));
    }

    private String extractField(MvcResult result, String field) throws Exception {
        String body = result.getResponse().getContentAsString();
        // Simple extraction — avoids adding a JSON library dependency in tests
        String search = "\"" + field + "\":";
        int start = body.indexOf(search) + search.length();
        int end = body.indexOf(",", start);
        if (end == -1) end = body.indexOf("}", start);
        String raw = body.substring(start, end).trim().replace("\"", "");
        return raw;
    }

    private String extractAlertId(MvcResult result) throws Exception {
        String body = result.getResponse().getContentAsString();
        // Array format: [{"id":1,...}]
        String search = "\"id\":";
        int start = body.indexOf(search) + search.length();
        int end = body.indexOf(",", start);
        return body.substring(start, end).trim();
    }
}
