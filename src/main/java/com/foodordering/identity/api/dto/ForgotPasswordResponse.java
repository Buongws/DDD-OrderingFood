package com.foodordering.identity.api.dto;

public record ForgotPasswordResponse(
        String resetToken,
        long expiresInSeconds
) {
}
