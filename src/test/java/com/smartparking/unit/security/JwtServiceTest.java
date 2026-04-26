package com.smartparking.unit.security;

import com.smartparking.security.JwtService;
import com.smartparking.testutil.TestDataFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Date;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("JwtService Unit Tests")
class JwtServiceTest {

    // 64-char secret (512-bit) → HS512
    private static final String SECRET =
            "3f8a1c2d4e5b6f7a8b9c0d1e2f3a4b5c6d7e8f9a0b1c2d3e4f5a6b7c8d9e0f1a";
    private static final long EXPIRY_MS = 3_600_000L; // 1 hour

    private JwtService jwtService;
    private UserDetails userDetails;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService();
        ReflectionTestUtils.setField(jwtService, "secretKey", SECRET);
        ReflectionTestUtils.setField(jwtService, "expirationMs", EXPIRY_MS);
        userDetails = TestDataFactory.anAdmin();
    }

    // ── Token Generation ──────────────────────────────────────────────────────

    @Test
    @DisplayName("generateToken should return a non-blank JWT string")
    void generateToken_shouldReturnNonBlankJwt() {
        // Act
        String token = jwtService.generateToken(userDetails);
        // Assert
        assertThat(token).isNotBlank().contains(".");
    }

    @Test
    @DisplayName("generateToken should encode username as subject claim")
    void generateToken_shouldEncodeUsernameAsSubject() {
        // Act
        String token = jwtService.generateToken(userDetails);
        // Assert
        assertThat(jwtService.extractUsername(token)).isEqualTo("admin");
    }

    @Test
    @DisplayName("generateToken should set expiry ~1 hour in the future")
    void generateToken_shouldSetExpiryOneHourAhead() {
        // Arrange
        long before = System.currentTimeMillis();
        // Act
        String token = jwtService.generateToken(userDetails);
        Date expiry = jwtService.extractExpiration(token);
        // Assert – expiry should be between now+59min and now+61min
        long nowMs = System.currentTimeMillis();
        assertThat(expiry.getTime()).isBetween(before + EXPIRY_MS - 5000, nowMs + EXPIRY_MS + 5000);
    }

    // ── Token Validation ──────────────────────────────────────────────────────

    @Test
    @DisplayName("isTokenValid should return true for a freshly issued token")
    void isTokenValid_withFreshToken_shouldReturnTrue() {
        // Arrange
        String token = jwtService.generateToken(userDetails);
        // Act + Assert
        assertThat(jwtService.isTokenValid(token, userDetails)).isTrue();
    }

    @Test
    @DisplayName("isTokenValid should return false when username does not match")
    void isTokenValid_withWrongUser_shouldReturnFalse() {
        // Arrange
        String token = jwtService.generateToken(userDetails);
        UserDetails otherUser = TestDataFactory.anOperator();
        // Act + Assert
        assertThat(jwtService.isTokenValid(token, otherUser)).isFalse();
    }

    @Test
    @DisplayName("isTokenValid should return false for an expired token")
    void isTokenValid_withExpiredToken_shouldReturnFalse() {
        // Arrange – set 1ms expiry
        ReflectionTestUtils.setField(jwtService, "expirationMs", 1L);
        String token = jwtService.generateToken(userDetails);
        // Act + Assert
        assertThat(jwtService.isTokenValid(token, userDetails)).isFalse();
    }

    @Test
    @DisplayName("isTokenExpired should return false for a fresh token")
    void isTokenExpired_withFreshToken_shouldReturnFalse() {
        String token = jwtService.generateToken(userDetails);
        assertThat(jwtService.isTokenExpired(token)).isFalse();
    }

    @Test
    @DisplayName("isTokenExpired should return true for an immediately expired token")
    void isTokenExpired_withExpiredToken_shouldReturnTrue() {
        ReflectionTestUtils.setField(jwtService, "expirationMs", 1L);
        String token = jwtService.generateToken(userDetails);
        assertThat(jwtService.isTokenExpired(token)).isTrue();
    }

    // ── Claims Extraction ─────────────────────────────────────────────────────

    @Test
    @DisplayName("extractUsername should return the correct username from a valid token")
    void extractUsername_shouldReturnCorrectUsername() {
        String token = jwtService.generateToken(userDetails);
        assertThat(jwtService.extractUsername(token)).isEqualTo("admin");
    }

    @Test
    @DisplayName("extractExpiration should return a future date for a fresh token")
    void extractExpiration_shouldReturnFutureDate() {
        String token = jwtService.generateToken(userDetails);
        assertThat(jwtService.extractExpiration(token)).isAfter(new Date());
    }

    @Test
    @DisplayName("extractExpirationAsLocalDateTime should return a valid LocalDateTime")
    void extractExpirationAsLocalDateTime_shouldReturnValue() {
        String token = jwtService.generateToken(userDetails);
        assertThat(jwtService.extractExpirationAsLocalDateTime(token)).isNotNull();
    }

    @Test
    @DisplayName("getExpirationMs should return configured value")
    void getExpirationMs_shouldReturnConfiguredValue() {
        assertThat(jwtService.getExpirationMs()).isEqualTo(EXPIRY_MS);
    }

    @Test
    @DisplayName("isTokenValid should return false for a tampered token")
    void isTokenValid_withTamperedToken_shouldReturnFalse() {
        String token = jwtService.generateToken(userDetails);
        String tampered = token.substring(0, token.length() - 4) + "XXXX";
        assertThat(jwtService.isTokenValid(tampered, userDetails)).isFalse();
    }
}

