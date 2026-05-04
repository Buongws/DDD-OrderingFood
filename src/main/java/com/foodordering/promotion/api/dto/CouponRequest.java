package com.foodordering.promotion.api.dto;

import com.foodordering.promotion.domain.DiscountType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.Instant;

public record CouponRequest(
        @NotBlank
        @Size(max = 60)
        String code,

        @NotNull
        DiscountType discountType,

        @NotNull
        @DecimalMin(value = "0.01")
        BigDecimal discountValue,

        @DecimalMin(value = "0.00")
        BigDecimal minimumOrderAmount,

        @DecimalMin(value = "0.00")
        BigDecimal maximumDiscountAmount,

        @Positive
        Integer totalUsageLimit,

        @Positive
        Integer perUserUsageLimit,

        Instant startsAt,

        Instant endsAt,

        Boolean active
) {

    public boolean activeOrDefault() {
        return active == null || active;
    }
}
