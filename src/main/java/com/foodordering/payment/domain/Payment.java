package com.foodordering.payment.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;

public class Payment {

    private final Long id;
    private final Long orderId;
    private final Long userId;
    private final PaymentMethod method;
    private final PaymentStatus status;
    private final BigDecimal amount;
    private final Instant createdAt;
    private final Instant updatedAt;

    public Payment(
            Long id,
            Long orderId,
            Long userId,
            PaymentMethod method,
            PaymentStatus status,
            BigDecimal amount,
            Instant createdAt,
            Instant updatedAt
    ) {
        this.id = id;
        this.orderId = Objects.requireNonNull(orderId, "orderId must not be null");
        this.userId = Objects.requireNonNull(userId, "userId must not be null");
        this.method = Objects.requireNonNull(method, "method must not be null");
        this.status = Objects.requireNonNull(status, "status must not be null");
        this.amount = requireMoney(amount);
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt must not be null");
        this.updatedAt = Objects.requireNonNull(updatedAt, "updatedAt must not be null");
    }

    public static Payment createCod(Long orderId, Long userId, BigDecimal amount) {
        Instant now = Instant.now();
        return new Payment(null, orderId, userId, PaymentMethod.COD, PaymentStatus.PENDING, amount, now, now);
    }

    public Payment updateStatus(PaymentStatus nextStatus) {
        if (!status.canTransitionTo(nextStatus)) {
            throw new InvalidPaymentOperationException("Payment status transition is not allowed");
        }
        return withStatus(nextStatus);
    }

    public Payment cancelIfPending() {
        if (status != PaymentStatus.PENDING) {
            return this;
        }
        return withStatus(PaymentStatus.CANCELLED);
    }

    public Payment markPaidIfPending() {
        if (status != PaymentStatus.PENDING) {
            return this;
        }
        return withStatus(PaymentStatus.PAID);
    }

    public PaymentSummary summary() {
        return new PaymentSummary(method, status, amount);
    }

    private Payment withStatus(PaymentStatus nextStatus) {
        return new Payment(id, orderId, userId, method, nextStatus, amount, createdAt, Instant.now());
    }

    private static BigDecimal requireMoney(BigDecimal value) {
        BigDecimal money = Objects.requireNonNull(value, "amount must not be null");
        if (money.compareTo(BigDecimal.ZERO) < 0) {
            throw new InvalidPaymentOperationException("Payment amount must not be negative");
        }
        return money;
    }

    public Long id() {
        return id;
    }

    public Long orderId() {
        return orderId;
    }

    public Long userId() {
        return userId;
    }

    public PaymentMethod method() {
        return method;
    }

    public PaymentStatus status() {
        return status;
    }

    public BigDecimal amount() {
        return amount;
    }

    public Instant createdAt() {
        return createdAt;
    }

    public Instant updatedAt() {
        return updatedAt;
    }
}
