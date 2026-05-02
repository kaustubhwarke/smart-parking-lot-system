package com.smartparking.integration;

import com.smartparking.dto.request.RegisterRequest;
import com.smartparking.enums.Role;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@DisplayName("Auth API Integration Tests")
class AuthControllerIntegrationTest extends BaseIntegrationTest {

    // ── POST /api/v1/auth/login ───────────────────────────────────────────────

    @Test
    @DisplayName("POST /login with valid credentials should return 200 and JWT token")
    void login_validCredentials_shouldReturn200WithToken() throws Exception {
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"admin\",\"password\":\"admin123\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.data.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.data.expiresInSeconds").value(3600))
                .andExpect(jsonPath("$.data.role").value("ADMIN"))
                .andExpect(jsonPath("$.data.username").value("admin"))
                .andExpect(jsonPath("$.traceId").isNotEmpty())
                .andExpect(jsonPath("$.spanId").isNotEmpty());
    }

    @Test
    @DisplayName("POST /login as operator should return OPERATOR role")
    void login_operatorCredentials_shouldReturnOperatorRole() throws Exception {
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"operator\",\"password\":\"op123\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.role").value("OPERATOR"));
    }

    @Test
    @DisplayName("POST /login with wrong password should return 401")
    void login_wrongPassword_shouldReturn401() throws Exception {
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"admin\",\"password\":\"wrongpass\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.traceId").isNotEmpty());
    }

    @Test
    @DisplayName("POST /login with unknown user should return 401")
    void login_unknownUser_shouldReturn401() throws Exception {
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"nobody\",\"password\":\"pass\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("POST /login with blank username should return 400 validation error")
    void login_blankUsername_shouldReturn400() throws Exception {
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"\",\"password\":\"pass\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Validation Failed"))
                .andExpect(jsonPath("$.details").isArray());
    }

    @Test
    @DisplayName("POST /login with missing body fields should return 400")
    void login_missingFields_shouldReturn400() throws Exception {
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    // ── POST /api/v1/auth/register ────────────────────────────────────────────

    @Test
    @DisplayName("POST /register with valid data should return 201 and JWT token")
    void register_validRequest_shouldReturn201WithToken() throws Exception {
        RegisterRequest req = new RegisterRequest();
        req.setUsername("newoperator");
        req.setPassword("pass1234");
        req.setFullName("New Op");
        req.setEmail("newop@test.com");
        req.setRole(Role.OPERATOR);

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.data.role").value("OPERATOR"))
                .andExpect(jsonPath("$.data.username").value("newoperator"));
    }

    @Test
    @DisplayName("POST /register with duplicate username should return 409")
    void register_duplicateUsername_shouldReturn409() throws Exception {
        RegisterRequest req = new RegisterRequest();
        req.setUsername("admin"); // already seeded
        req.setPassword("pass1234");
        req.setFullName("Duplicate");
        req.setEmail("dup@test.com");
        req.setRole(Role.OPERATOR);

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(req)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    @DisplayName("POST /register with invalid email should return 400")
    void register_invalidEmail_shouldReturn400() throws Exception {
        RegisterRequest req = new RegisterRequest();
        req.setUsername("testuser2");
        req.setPassword("pass1234");
        req.setFullName("Test");
        req.setEmail("not-an-email");
        req.setRole(Role.OPERATOR);

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(req)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details").isArray());
    }

    @Test
    @DisplayName("POST /register with short password should return 400")
    void register_shortPassword_shouldReturn400() throws Exception {
        RegisterRequest req = new RegisterRequest();
        req.setUsername("testuser3");
        req.setPassword("abc"); // < 6 chars
        req.setFullName("Test");
        req.setEmail("t3@test.com");
        req.setRole(Role.OPERATOR);

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(req)))
                .andExpect(status().isBadRequest());
    }

    // ── Security ─────────────────────────────────────────────────────────────

    @Test
    @DisplayName("Auth endpoints should be accessible without token (public)")
    void authEndpoints_shouldBePublic() throws Exception {
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"admin\",\"password\":\"admin123\"}"))
                .andExpect(status().isOk()); // NOT 401/403
    }
}

