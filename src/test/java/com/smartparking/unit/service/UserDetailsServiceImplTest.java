package com.smartparking.unit.service;

import com.smartparking.repository.UserRepository;
import com.smartparking.service.impl.UserDetailsServiceImpl;
import com.smartparking.testutil.TestDataFactory;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("UserDetailsServiceImpl Unit Tests")
class UserDetailsServiceImplTest {

    @Mock
    private UserRepository userRepository;
    @InjectMocks
    private UserDetailsServiceImpl userDetailsService;

    @Test
    @DisplayName("loadUserByUsername should return UserDetails when user exists")
    void loadUserByUsername_exists_shouldReturnUserDetails() {
        // Arrange
        when(userRepository.findByUsername("admin"))
                .thenReturn(Optional.of(TestDataFactory.anAdmin()));
        // Act
        UserDetails result = userDetailsService.loadUserByUsername("admin");
        // Assert
        assertThat(result.getUsername()).isEqualTo("admin");
        assertThat(result.getAuthorities())
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
    }

    @Test
    @DisplayName("loadUserByUsername should throw UsernameNotFoundException when user not found")
    void loadUserByUsername_notFound_shouldThrowUsernameNotFoundException() {
        // Arrange
        when(userRepository.findByUsername("ghost")).thenReturn(Optional.empty());
        // Act + Assert
        assertThatThrownBy(() -> userDetailsService.loadUserByUsername("ghost"))
                .isInstanceOf(UsernameNotFoundException.class)
                .hasMessageContaining("ghost");
    }
}

