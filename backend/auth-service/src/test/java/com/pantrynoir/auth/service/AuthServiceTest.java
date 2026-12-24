package com.pantrynoir.auth.service;

import com.pantrynoir.auth.dto.AuthResponse;
import com.pantrynoir.auth.dto.LoginRequest;
import com.pantrynoir.auth.dto.RegisterRequest;
import com.pantrynoir.auth.entity.Role;
import com.pantrynoir.auth.entity.User;
import com.pantrynoir.auth.exception.DuplicateEmailException;
import com.pantrynoir.auth.exception.InvalidCredentialsException;
import com.pantrynoir.auth.repository.UserRepository;
import com.pantrynoir.auth.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    private static final String TEST_SECRET =
            "pantry-noir-unit-test-secret-key-at-least-256-bits-long-12345";

    @Mock
    private UserRepository userRepository;

    private PasswordEncoder passwordEncoder;
    private JwtService jwtService;
    private AuthService authService;

    @BeforeEach
    void setUp() {
        passwordEncoder = new BCryptPasswordEncoder();
        jwtService = new JwtService(TEST_SECRET, 3600_000L);
        authService = new AuthService(userRepository, passwordEncoder, jwtService);
    }

    @Test
    void registerHashesPasswordAndReturnsJwt() {
        when(userRepository.findByEmail("claire@example.com")).thenReturn(Optional.empty());
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User u = invocation.getArgument(0);
            u.setId(1L);
            return u;
        });

        AuthResponse response = authService.register(
                new RegisterRequest("  Claire  ", " CLAIRE@Example.com ", "StrongPass123"));

        assertNotNull(response.token());
        assertEquals("Bearer", response.tokenType());
        assertEquals("claire@example.com", response.user().email());
        assertEquals("Claire", response.user().name());
        assertTrue(jwtService.isTokenValid(response.token()));
    }

    @Test
    void registerRejectsDuplicateEmail() {
        when(userRepository.findByEmail("claire@example.com")).thenReturn(Optional.of(new User()));

        assertThrows(DuplicateEmailException.class, () ->
                authService.register(new RegisterRequest("Claire", "claire@example.com", "StrongPass123")));
    }

    @Test
    void loginWithValidCredentialsReturnsJwt() {
        User existing = new User("Claire", "claire@example.com", passwordEncoder.encode("StrongPass123"), Role.USER);
        existing.setId(9L);
        when(userRepository.findByEmail("claire@example.com")).thenReturn(Optional.of(existing));

        AuthResponse response = authService.login(new LoginRequest("claire@example.com", "StrongPass123"));
        assertTrue(jwtService.isTokenValid(response.token()));
        assertEquals(9L, response.user().id());
    }

    @Test
    void loginWithWrongPasswordThrowsUnauthorized() {
        User existing = new User("Claire", "claire@example.com", passwordEncoder.encode("StrongPass123"), Role.USER);
        existing.setId(9L);
        when(userRepository.findByEmail("claire@example.com")).thenReturn(Optional.of(existing));

        assertThrows(InvalidCredentialsException.class, () ->
                authService.login(new LoginRequest("claire@example.com", "WrongPass999")));
    }
}
