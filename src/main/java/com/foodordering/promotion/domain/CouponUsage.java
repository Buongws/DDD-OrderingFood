package com.foodordering.promotion.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.Objects;

public class CouponUsage {

    private final Long id;
    private final Long couponId;
    private final String couponCode;
    private final Long userId;
    private final Long orderId;
    private final BigDecimal orderSubtotal;
    private final BigDecimal discountAmount;
    private final BigDecimal finalTotal;
    private final Instant usedAt;

    public CouponUsage(
            Long id,
            Long couponId,
            String couponCode,
            Long userId,
            Long orderId,
            BigDecimal orderSubtotal,
            BigDecimal discountAmount,
            BigDecimal finalTotal,
            Instant usedAt
    ) {
        this.id = id;
        this.couponId = Objects.requireNonNull(couponId, "couponId must not be null");
        this.couponCode = requireText(couponCode, "couponCode");
        this.userId = Objects.requireNonNull(userId, "userId must not be null");
        this.orderId = Objects.requireNonNull(orderId, "orderId must not be null");
        this.orderSubtotal = requireNonNegativeMoney(orderSubtotal, "orderSubtotal");
        this.discountAmount = requireNonNegativeMoney(discountAmount, "discountAmount");
        this.finalTotal = requireNonNegativeMoney(finalTotal, "finalTotal");
        this.usedAt = Objects.requireNonNull(usedAt, "usedAt must not be null");
    }

    public static CouponUsage create(Long userId, Long orderId, CouponDiscount discount) {
        return new CouponUsage(
                null,
                discount.coupon().id(),
                discount.coupon().code(),
                userId,
                orderId,
                discount.subtotal(),
                discount.discountAmount(),
                discount.finalTotal(),
                Instant.now()
        );
    }

    private static String requireText(String value, String fieldName) {
        String trimmed = Objects.requireNonNull(value, fieldName + " must not be null").trim();
        if (trimmed.isEmpty()) {
            throw new InvalidCouponOperationException(fieldName + " must not be blank");
        }
        return trimmed;
    }

    private static BigDecimal requireNonNegativeMoney(BigDecimal value, String fieldName) {
        BigDecimal money = Objects.requireNonNull(value, fieldName + " must not be null");
        if (money.compareTo(BigDecimal.ZERO) < 0) {
            throw new InvalidCouponOperationException(fieldName + " must not be negative");
        }
        return money.setScale(2, RoundingMode.HALF_UP);
    }

    public Long id() {
        return id;
    }

    public Long couponId() {
        return couponId;
    }

    public String couponCode() {
        return couponCode;
    }

    public Long userId() {
        return userId;
    }

    public Long orderId() {
        return orderId;
    }

    public BigDecimal orderSubtotal() {
        return orderSubtotal;
    }

    public BigDecimal discountAmount() {
        return discountAmount;
    }

    public BigDecimal finalTotal() {
        return finalTotal;
    }

    public Instant usedAt() {
        return usedAt;
    }
}
