package com.foodordering.identity.application;

public record AuthResult(
        UserProfile profile,
        String accessToken,
        String tokenType,
        long expiresInSeconds
) {
}
