package com.pantrynoir.auth.security;

import com.pantrynoir.auth.entity.Role;
import com.pantrynoir.auth.entity.User;
import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private static final String TEST_SECRET =
            "pantry-noir-unit-test-secret-key-at-least-256-bits-long-12345";

    @Test
    void generateAndValidateTokenContainsExpectedClaims() {
        JwtService jwtService = new JwtService(TEST_SECRET, 3600_000L);
        User user = new User("Claire", "claire@pantrynoir.com", "hashed", Role.USER);
        user.setId(42L);

        String token = jwtService.generateToken(user);

        assertTrue(jwtService.isTokenValid(token));
        Claims claims = jwtService.parseAndValidate(token);
        assertEquals(42L, jwtService.extractUserId(claims));
        assertEquals("claire@pantrynoir.com", claims.get("email", String.class));
        assertEquals("Claire", claims.get("name", String.class));
        assertEquals("USER", claims.get("role", String.class));
    }

    @Test
    void invalidTokenIsRejected() {
        JwtService jwtService = new JwtService(TEST_SECRET, 3600_000L);
        assertFalse(jwtService.isTokenValid("not.a.valid.jwt"));
    }

    @Test
    void expiredTokenIsRejected() {
        JwtService jwtService = new JwtService(TEST_SECRET, -1000L);
        User user = new User("Claire", "claire@pantrynoir.com", "hashed", Role.USER);
        user.setId(7L);

        String token = jwtService.generateToken(user);
        assertFalse(jwtService.isTokenValid(token));
    }

    @Test
    void shortSecretThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> new JwtService("too-short", 3600_000L));
    }
}
