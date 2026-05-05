package com.foodordering.promotion.api.dto;

import java.math.BigDecimal;

public record CouponValidationResponse(
        BigDecimal subtotal,
        BigDecimal discountAmount,
        BigDecimal finalTotal,
        String currency,
        CouponSummaryResponse coupon
) {
}
