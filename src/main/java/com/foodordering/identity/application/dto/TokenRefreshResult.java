package com.foodordering.identity.application.dto;

public record TokenRefreshResult(
        String accessToken,
        String tokenType,
        long expiresInSeconds
) {
}
