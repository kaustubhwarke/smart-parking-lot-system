package com.smartparking.unit.service;

import com.smartparking.dto.request.LoginRequest;
import com.smartparking.dto.request.RegisterRequest;
import com.smartparking.dto.response.AuthResponse;
import com.smartparking.entity.User;
import com.smartparking.enums.Role;
import com.smartparking.exception.DuplicateResourceException;
import com.smartparking.repository.UserRepository;
import com.smartparking.security.JwtService;
import com.smartparking.service.impl.AuthServiceImpl;
import com.smartparking.testutil.TestDataFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("AuthServiceImpl Unit Tests")
class AuthServiceImplTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private JwtService jwtService;
    @Mock
    private AuthenticationManager authenticationManager;
    @InjectMocks
    private AuthServiceImpl authService;

    private RegisterRequest registerRequest;
    private LoginRequest loginRequest;
    private User adminUser;

    @BeforeEach
    void setUp() {
        adminUser = TestDataFactory.anAdmin();

        registerRequest = new RegisterRequest();
        registerRequest.setUsername("newuser");
        registerRequest.setPassword("pass123");
        registerRequest.setFullName("New User");
        registerRequest.setEmail("newuser@test.com");
        registerRequest.setRole(Role.OPERATOR);

        loginRequest = new LoginRequest();
        loginRequest.setUsername("admin");
        loginRequest.setPassword("admin123");
    }

    // ── register ─────────────────────────────────────────────────────────────

    @Test
    @DisplayName("register should save user and return AuthResponse with token")
    void register_newUser_shouldReturnAuthResponse() {
        // Arrange
        when(userRepository.existsByUsername("newuser")).thenReturn(false);
        when(userRepository.existsByEmail("newuser@test.com")).thenReturn(false);
        when(passwordEncoder.encode("pass123")).thenReturn("$2a$encoded");
        when(userRepository.save(any(User.class))).thenReturn(adminUser);
        when(jwtService.generateToken(any(User.class))).thenReturn("jwt.token.here");
        when(jwtService.getExpirationMs()).thenReturn(3600000L);
        // Act
        AuthResponse result = authService.register(registerRequest);
        // Assert
        assertThat(result.getAccessToken()).isEqualTo("jwt.token.here");
        assertThat(result.getTokenType()).isEqualTo("Bearer");
        assertThat(result.getExpiresInSeconds()).isEqualTo(3600L);
        verify(userRepository).save(any(User.class));
        verify(passwordEncoder).encode("pass123");
    }

    @Test
    @DisplayName("register should throw DuplicateResourceException when username is taken")
    void register_duplicateUsername_shouldThrowException() {
        // Arrange
        when(userRepository.existsByUsername("newuser")).thenReturn(true);
        // Act + Assert
        assertThatThrownBy(() -> authService.register(registerRequest))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("newuser");
        verify(userRepository, never()).save(any());
    }

    @Test
    @DisplayName("register should throw DuplicateResourceException when email is taken")
    void register_duplicateEmail_shouldThrowException() {
        // Arrange
        when(userRepository.existsByUsername("newuser")).thenReturn(false);
        when(userRepository.existsByEmail("newuser@test.com")).thenReturn(true);
        // Act + Assert
        assertThatThrownBy(() -> authService.register(registerRequest))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("newuser@test.com");
        verify(userRepository, never()).save(any());
    }

    // ── login ─────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("login should return AuthResponse with token on valid credentials")
    void login_validCredentials_shouldReturnToken() {
        // Arrange
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(null); // no exception = authenticated
        when(userRepository.findByUsername("admin")).thenReturn(Optional.of(adminUser));
        when(jwtService.generateToken(adminUser)).thenReturn("jwt.token.here");
        when(jwtService.getExpirationMs()).thenReturn(3600000L);
        // Act
        AuthResponse result = authService.login(loginRequest);
        // Assert
        assertThat(result.getAccessToken()).isEqualTo("jwt.token.here");
        assertThat(result.getUsername()).isEqualTo("admin");
        assertThat(result.getRole()).isEqualTo(Role.ADMIN);
    }

    @Test
    @DisplayName("login should propagate BadCredentialsException from AuthenticationManager")
    void login_invalidCredentials_shouldThrowBadCredentials() {
        // Arrange
        when(authenticationManager.authenticate(any()))
                .thenThrow(new BadCredentialsException("Bad credentials"));
        // Act + Assert
        assertThatThrownBy(() -> authService.login(loginRequest))
                .isInstanceOf(BadCredentialsException.class);
        verify(userRepository, never()).findByUsername(any());
    }
}

