package com.foodordering.promotion.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CouponValidationRequest(
        @NotBlank
        @Size(max = 60)
        String code
) {
}
