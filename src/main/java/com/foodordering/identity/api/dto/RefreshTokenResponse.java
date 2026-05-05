package com.foodordering.identity.api.dto;

public record RefreshTokenResponse(
        String accessToken,
        String tokenType,
        long expiresInSeconds
) {
}
