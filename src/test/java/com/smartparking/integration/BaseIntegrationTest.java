package com.smartparking.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.smartparking.dto.request.LoginRequest;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Base class for all integration tests.
 * Spins up a full Spring context with H2 in-memory DB.
 * Obtains real JWT tokens for admin/operator before each test class.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_CLASS)
public abstract class BaseIntegrationTest {

    @Autowired
    protected MockMvc mockMvc;
    @Autowired
    protected ObjectMapper objectMapper;

    protected String adminToken;
    protected String operatorToken;

    @BeforeEach
    void obtainTokens() throws Exception {
        adminToken = loginAndGetToken("admin", "admin123");
        operatorToken = loginAndGetToken("operator", "op123");
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    protected String loginAndGetToken(String username, String password) throws Exception {
        LoginRequest req = new LoginRequest();
        req.setUsername(username);
        req.setPassword(password);

        MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andReturn();

        String body = result.getResponse().getContentAsString();
        return objectMapper.readTree(body).at("/data/accessToken").asText();
    }

    /**
     * Adds Bearer token to the request using the admin token.
     */
    protected MockHttpServletRequestBuilder withAdmin(MockHttpServletRequestBuilder req) {
        return req.header("Authorization", "Bearer " + adminToken);
    }

    /**
     * Adds Bearer token to the request using the operator token.
     */
    protected MockHttpServletRequestBuilder withOperator(MockHttpServletRequestBuilder req) {
        return req.header("Authorization", "Bearer " + operatorToken);
    }

    protected String json(Object obj) throws Exception {
        return objectMapper.writeValueAsString(obj);
    }

    /**
     * Extracts a JSON path value from a MockMvc response body.
     */
    protected String extract(MvcResult result, String jsonPath) throws Exception {
        String body = result.getResponse().getContentAsString();
        String[] parts = jsonPath.split("/");
        com.fasterxml.jackson.databind.JsonNode node = objectMapper.readTree(body);
        for (String part : parts) {
            if (!part.isEmpty()) node = node.get(part);
        }
        return node.asText();
    }

    /**
     * Generates a unique license plate for each test to avoid data conflicts.
     */
    protected String uniquePlate() {
        return "TP" + System.currentTimeMillis() % 100000;
    }
}

