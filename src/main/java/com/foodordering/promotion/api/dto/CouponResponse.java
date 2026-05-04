package com.foodordering.promotion.api.dto;

import com.foodordering.promotion.domain.DiscountType;
import java.math.BigDecimal;
import java.time.Instant;

public record CouponResponse(
        Long id,
        String code,
        DiscountType discountType,
        BigDecimal discountValue,
        BigDecimal minimumOrderAmount,
        BigDecimal maximumDiscountAmount,
        Integer totalUsageLimit,
        Integer perUserUsageLimit,
        Instant startsAt,
        Instant endsAt,
        boolean active,
        Instant createdAt,
        Instant updatedAt
) {
}
