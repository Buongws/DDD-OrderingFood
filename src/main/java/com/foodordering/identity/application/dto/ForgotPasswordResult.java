package com.foodordering.identity.application.dto;

public record ForgotPasswordResult(
        String resetToken,
        long expiresInSeconds
) {
}
