package com.smartparking.unit.security;

import com.smartparking.security.JwtAuthFilter;
import com.smartparking.security.JwtService;
import com.smartparking.testutil.TestDataFactory;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("JwtAuthFilter Unit Tests")
class JwtAuthFilterTest {

    @Mock
    private JwtService jwtService;
    @Mock
    private UserDetailsService userDetailsService;
    @Mock
    private HttpServletRequest request;
    @Mock
    private HttpServletResponse response;
    @Mock
    private FilterChain filterChain;

    @InjectMocks
    private JwtAuthFilter jwtAuthFilter;

    @BeforeEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    @DisplayName("doFilterInternal should proceed without auth when no Authorization header")
    void doFilter_noAuthHeader_shouldProceedWithoutAuth() throws Exception {
        // Arrange
        when(request.getHeader("Authorization")).thenReturn(null);
        // Act
        jwtAuthFilter.doFilter(request, response, filterChain);
        // Assert
        verify(filterChain).doFilter(request, response);
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
        verifyNoInteractions(jwtService, userDetailsService);
    }

    @Test
    @DisplayName("doFilterInternal should proceed without auth when header does not start with Bearer")
    void doFilter_nonBearerHeader_shouldProceedWithoutAuth() throws Exception {
        // Arrange
        when(request.getHeader("Authorization")).thenReturn("Basic dXNlcjpwYXNz");
        // Act
        jwtAuthFilter.doFilter(request, response, filterChain);
        // Assert
        verify(filterChain).doFilter(request, response);
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
        verifyNoInteractions(jwtService, userDetailsService);
    }

    @Test
    @DisplayName("doFilterInternal should set authentication when token is valid")
    void doFilter_validToken_shouldSetAuthentication() throws Exception {
        // Arrange
        String token = "valid.jwt.token";
        UserDetails userDetails = TestDataFactory.anAdmin();
        when(request.getHeader("Authorization")).thenReturn("Bearer " + token);
        when(jwtService.extractUsername(token)).thenReturn("admin");
        when(userDetailsService.loadUserByUsername("admin")).thenReturn(userDetails);
        when(jwtService.isTokenValid(token, userDetails)).thenReturn(true);
        // Act
        jwtAuthFilter.doFilter(request, response, filterChain);
        // Assert
        verify(filterChain).doFilter(request, response);
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNotNull();
        assertThat(SecurityContextHolder.getContext().getAuthentication().getName()).isEqualTo("admin");
    }

    @Test
    @DisplayName("doFilterInternal should not set auth when token is invalid")
    void doFilter_invalidToken_shouldNotSetAuthentication() throws Exception {
        // Arrange
        String token = "invalid.jwt.token";
        UserDetails userDetails = TestDataFactory.anAdmin();
        when(request.getHeader("Authorization")).thenReturn("Bearer " + token);
        when(jwtService.extractUsername(token)).thenReturn("admin");
        when(userDetailsService.loadUserByUsername("admin")).thenReturn(userDetails);
        when(jwtService.isTokenValid(token, userDetails)).thenReturn(false);
        // Act
        jwtAuthFilter.doFilter(request, response, filterChain);
        // Assert
        verify(filterChain).doFilter(request, response);
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
    }

    @Test
    @DisplayName("doFilterInternal should proceed and not crash when extractUsername throws exception")
    void doFilter_jwtParsingException_shouldProceedSafely() throws Exception {
        // Arrange
        String token = "malformed.token";
        when(request.getHeader("Authorization")).thenReturn("Bearer " + token);
        when(jwtService.extractUsername(token)).thenThrow(new RuntimeException("bad token"));
        // Act
        jwtAuthFilter.doFilter(request, response, filterChain);
        // Assert – chain still called, no exception propagated
        verify(filterChain).doFilter(request, response);
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
    }
}

