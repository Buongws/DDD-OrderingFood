package com.foodordering.identity.application.dto;

public record AuthResult(
        UserProfile profile,
        String accessToken,
        String refreshToken,
        String tokenType,
        long expiresInSeconds
) {
}
