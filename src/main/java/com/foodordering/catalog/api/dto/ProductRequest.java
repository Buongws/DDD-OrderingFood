package com.foodordering.catalog.api.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record ProductRequest(
        @NotNull
        Long categoryId,

        @NotBlank
        @Size(max = 160)
        String name,

        @Size(max = 1000)
        String description,

        @NotNull
        @DecimalMin(value = "0.01")
        BigDecimal basePrice,

        @Size(max = 500)
        String imageUrl,

        Boolean available
) {

    public boolean availableOrDefault() {
        return available == null || available;
    }
}
