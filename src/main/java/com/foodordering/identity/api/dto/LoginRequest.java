package com.foodordering.identity.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @Schema(example = "customer@example.com")
        @NotBlank
        @Email
        String email,

        @Schema(example = "StrongPassword123")
        @NotBlank
        String password
) {
}
