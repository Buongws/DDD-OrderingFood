package com.foodordering.promotion.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.Locale;
import java.util.Objects;

public class Coupon {

    private static final BigDecimal ONE_HUNDRED = new BigDecimal("100");

    private final Long id;
    private final String code;
    private final String normalizedCode;
    private final DiscountType discountType;
    private final BigDecimal discountValue;
    private final BigDecimal minimumOrderAmount;
    private final BigDecimal maximumDiscountAmount;
    private final Integer totalUsageLimit;
    private final Integer perUserUsageLimit;
    private final Instant startsAt;
    private final Instant endsAt;
    private final boolean active;
    private final Instant createdAt;
    private final Instant updatedAt;

    public Coupon(
            Long id,
            String code,
            String normalizedCode,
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
        this.id = id;
        this.code = requireCode(code);
        this.normalizedCode = normalizedCode == null ? normalizeCode(code) : requireCode(normalizedCode).toUpperCase(Locale.ROOT);
        this.discountType = Objects.requireNonNull(discountType, "discountType must not be null");
        this.discountValue = requirePositiveMoney(discountValue, "discountValue");
        this.minimumOrderAmount = requireOptionalNonNegativeMoney(minimumOrderAmount, "minimumOrderAmount");
        this.maximumDiscountAmount = requireOptionalNonNegativeMoney(maximumDiscountAmount, "maximumDiscountAmount");
        this.totalUsageLimit = requireOptionalPositive(totalUsageLimit, "totalUsageLimit");
        this.perUserUsageLimit = requireOptionalPositive(perUserUsageLimit, "perUserUsageLimit");
        this.startsAt = startsAt;
        this.endsAt = endsAt;
        if (startsAt != null && endsAt != null && startsAt.isAfter(endsAt)) {
            throw new InvalidCouponOperationException("Coupon start time must be before end time");
        }
        this.active = active;
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt must not be null");
        this.updatedAt = Objects.requireNonNull(updatedAt, "updatedAt must not be null");
    }

    public static Coupon create(
            String code,
            DiscountType discountType,
            BigDecimal discountValue,
            BigDecimal minimumOrderAmount,
            BigDecimal maximumDiscountAmount,
            Integer totalUsageLimit,
            Integer perUserUsageLimit,
            Instant startsAt,
            Instant endsAt,
            boolean active
    ) {
        Instant now = Instant.now();
        return new Coupon(
                null,
                code,
                normalizeCode(code),
                discountType,
                discountValue,
                minimumOrderAmount,
                maximumDiscountAmount,
                totalUsageLimit,
                perUserUsageLimit,
                startsAt,
                endsAt,
                active,
                now,
                now
        );
    }

    public Coupon update(
            String code,
            DiscountType discountType,
            BigDecimal discountValue,
            BigDecimal minimumOrderAmount,
            BigDecimal maximumDiscountAmount,
            Integer totalUsageLimit,
            Integer perUserUsageLimit,
            Instant startsAt,
            Instant endsAt,
            boolean active
    ) {
        return new Coupon(
                id,
                code,
                normalizeCode(code),
                discountType,
                discountValue,
                minimumOrderAmount,
                maximumDiscountAmount,
                totalUsageLimit,
                perUserUsageLimit,
                startsAt,
                endsAt,
                active,
                createdAt,
                Instant.now()
        );
    }

    public Coupon deactivate() {
        return new Coupon(
                id,
                code,
                normalizedCode,
                discountType,
                discountValue,
                minimumOrderAmount,
                maximumDiscountAmount,
                totalUsageLimit,
                perUserUsageLimit,
                startsAt,
                endsAt,
                false,
                createdAt,
                Instant.now()
        );
    }

    public CouponDiscount validateAndCalculate(BigDecimal subtotal, long totalUsageCount, long userUsageCount, Instant now) {
        BigDecimal safeSubtotal = requireNonNegativeMoney(subtotal, "subtotal");
        if (!active) {
            throw new InvalidCouponOperationException("Coupon is inactive");
        }
        if (startsAt != null && now.isBefore(startsAt)) {
            throw new InvalidCouponOperationException("Coupon is not active yet");
        }
        if (endsAt != null && now.isAfter(endsAt)) {
            throw new InvalidCouponOperationException("Coupon is expired");
        }
        if (minimumOrderAmount != null && safeSubtotal.compareTo(minimumOrderAmount) < 0) {
            throw new InvalidCouponOperationException("Order subtotal is below coupon minimum");
        }
        if (totalUsageLimit != null && totalUsageCount >= totalUsageLimit) {
            throw new InvalidCouponOperationException("Coupon total usage limit exceeded");
        }
        if (perUserUsageLimit != null && userUsageCount >= perUserUsageLimit) {
            throw new InvalidCouponOperationException("Coupon per-user usage limit exceeded");
        }

        BigDecimal discount = calculateDiscount(safeSubtotal);
        BigDecimal finalTotal = safeSubtotal.subtract(discount);
        if (finalTotal.compareTo(BigDecimal.ZERO) < 0) {
            finalTotal = BigDecimal.ZERO;
        }
        return new CouponDiscount(this, money(safeSubtotal), money(discount), money(finalTotal));
    }

    private BigDecimal calculateDiscount(BigDecimal subtotal) {
        BigDecimal discount;
        if (discountType == DiscountType.FIXED_AMOUNT) {
            discount = discountValue.min(subtotal);
        } else {
            discount = subtotal.multiply(discountValue).divide(ONE_HUNDRED, 2, RoundingMode.HALF_UP);
            if (maximumDiscountAmount != null) {
                discount = discount.min(maximumDiscountAmount);
            }
        }
        return money(discount.min(subtotal));
    }

    public static String normalizeCode(String code) {
        return requireCode(code).toUpperCase(Locale.ROOT);
    }

    private static String requireCode(String value) {
        String trimmed = Objects.requireNonNull(value, "code must not be null").trim();
        if (trimmed.isEmpty()) {
            throw new InvalidCouponOperationException("Coupon code must not be blank");
        }
        return trimmed;
    }

    private static BigDecimal requirePositiveMoney(BigDecimal value, String fieldName) {
        BigDecimal money = Objects.requireNonNull(value, fieldName + " must not be null");
        if (money.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidCouponOperationException(fieldName + " must be positive");
        }
        return money(money);
    }

    private static BigDecimal requireNonNegativeMoney(BigDecimal value, String fieldName) {
        BigDecimal money = Objects.requireNonNull(value, fieldName + " must not be null");
        if (money.compareTo(BigDecimal.ZERO) < 0) {
            throw new InvalidCouponOperationException(fieldName + " must not be negative");
        }
        return money(money);
    }

    private static BigDecimal requireOptionalNonNegativeMoney(BigDecimal value, String fieldName) {
        if (value == null) {
            return null;
        }
        if (value.compareTo(BigDecimal.ZERO) < 0) {
            throw new InvalidCouponOperationException(fieldName + " must not be negative");
        }
        return money(value);
    }

    private static Integer requireOptionalPositive(Integer value, String fieldName) {
        if (value == null) {
            return null;
        }
        if (value < 1) {
            throw new InvalidCouponOperationException(fieldName + " must be positive");
        }
        return value;
    }

    private static BigDecimal money(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP);
    }

    public Long id() {
        return id;
    }

    public String code() {
        return code;
    }

    public String normalizedCode() {
        return normalizedCode;
    }

    public DiscountType discountType() {
        return discountType;
    }

    public BigDecimal discountValue() {
        return discountValue;
    }

    public BigDecimal minimumOrderAmount() {
        return minimumOrderAmount;
    }

    public BigDecimal maximumDiscountAmount() {
        return maximumDiscountAmount;
    }

    public Integer totalUsageLimit() {
        return totalUsageLimit;
    }

    public Integer perUserUsageLimit() {
        return perUserUsageLimit;
    }

    public Instant startsAt() {
        return startsAt;
    }

    public Instant endsAt() {
        return endsAt;
    }

    public boolean active() {
        return active;
    }

    public Instant createdAt() {
        return createdAt;
    }

    public Instant updatedAt() {
        return updatedAt;
    }
}
