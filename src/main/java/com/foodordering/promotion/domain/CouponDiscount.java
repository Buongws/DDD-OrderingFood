package com.foodordering.promotion.domain;

import java.math.BigDecimal;

public record CouponDiscount(
        Coupon coupon,
        BigDecimal subtotal,
        BigDecimal discountAmount,
        BigDecimal finalTotal
) {
}
