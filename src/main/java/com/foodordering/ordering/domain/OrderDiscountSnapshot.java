package com.foodordering.ordering.domain;

import java.math.BigDecimal;
import java.util.Objects;

public record OrderDiscountSnapshot(
        Long couponId,
        String couponCode,
        String discountType,
        BigDecimal discountValue,
        BigDecimal subtotalBeforeDiscount,
        BigDecimal discountAmount,
        BigDecimal finalTotal
) {

    public OrderDiscountSnapshot {
        Objects.requireNonNull(couponId, "couponId must not be null");
        Objects.requireNonNull(couponCode, "couponCode must not be null");
        Objects.requireNonNull(discountType, "discountType must not be null");
        Objects.requireNonNull(discountValue, "discountValue must not be null");
        Objects.requireNonNull(subtotalBeforeDiscount, "subtotalBeforeDiscount must not be null");
        Objects.requireNonNull(discountAmount, "discountAmount must not be null");
        Objects.requireNonNull(finalTotal, "finalTotal must not be null");
    }
}
