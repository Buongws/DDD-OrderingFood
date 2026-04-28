package com.foodordering.identity.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateProfileRequest(
        @Schema(example = "Customer One")
        @NotBlank
        @Size(max = 120)
        String fullName
) {
}
