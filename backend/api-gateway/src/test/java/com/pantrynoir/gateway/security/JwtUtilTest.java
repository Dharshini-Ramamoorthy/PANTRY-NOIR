package com.pantrynoir.gateway.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

class JwtUtilTest {

    private static final String TEST_SECRET =
            "pantry-noir-unit-test-secret-key-at-least-256-bits-long-12345";

    @Test
    void parsesValidTokenIssuedWithMatchingSecret() {
        String token = Jwts.builder()
                .subject("15")
                .claim("email", "chef@pantrynoir.com")
                .claim("role", "USER")
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + 60_000))
                .signWith(Keys.hmacShaKeyFor(TEST_SECRET.getBytes(StandardCharsets.UTF_8)))
                .compact();

        JwtUtil jwtUtil = new JwtUtil(TEST_SECRET);
        Claims claims = jwtUtil.parseAndValidate(token);

        assertEquals("15", claims.getSubject());
        assertEquals("chef@pantrynoir.com", claims.get("email", String.class));
        assertEquals("USER", claims.get("role", String.class));
    }

    @Test
    void rejectsTokenSignedWithDifferentSecret() {
        String otherSecret = "another-secret-key-that-does-not-match-at-all-123456";
        String token = Jwts.builder()
                .subject("15")
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + 60_000))
                .signWith(Keys.hmacShaKeyFor(otherSecret.getBytes(StandardCharsets.UTF_8)))
                .compact();

        JwtUtil jwtUtil = new JwtUtil(TEST_SECRET);
        assertThrows(Exception.class, () -> jwtUtil.parseAndValidate(token));
    }
}
