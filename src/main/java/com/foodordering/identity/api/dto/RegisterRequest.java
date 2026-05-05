package com.foodordering.identity.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @Schema(example = "customer@example.com")
        @NotBlank
        @Email
        String email,

        @Schema(example = "StrongPassword123")
        @NotBlank
        @Size(min = 8, max = 100)
        String password,

        @Schema(example = "Customer One")
        @NotBlank
        @Size(max = 120)
        String fullName
) {
}
