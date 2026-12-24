package com.pantrynoir.auth.dto;

public record AuthResponse(
        String token,
        String tokenType,
        long expiresInMs,
        UserProfileResponse user
) {
    public AuthResponse(String token, long expiresInMs, UserProfileResponse user) {
        this(token, "Bearer", expiresInMs, user);
    }
}
