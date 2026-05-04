package com.foodordering.catalog.api.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record ProductToppingRequest(
        @NotBlank
        @Size(max = 120)
        String name,

        @NotNull
        @DecimalMin("0.00")
        BigDecimal additionalPrice,

        Boolean required,

        Boolean available,

        @NotNull
        @Min(0)
        Integer displayOrder
) {

    public boolean requiredOrDefault() {
        return required != null && required;
    }

    public boolean availableOrDefault() {
        return available == null || available;
    }
}
