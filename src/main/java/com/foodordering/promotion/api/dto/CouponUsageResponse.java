package com.foodordering.promotion.api.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record CouponUsageResponse(
        Long id,
        Long couponId,
        String couponCode,
        Long orderId,
        BigDecimal orderSubtotal,
        BigDecimal discountAmount,
        BigDecimal finalTotal,
        Instant usedAt
) {
}
