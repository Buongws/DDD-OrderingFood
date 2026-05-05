package com.foodordering.payment.domain;

public enum PaymentStatus {
    PENDING,
    PAID,
    FAILED,
    REFUNDED,
    CANCELLED;

    public boolean terminal() {
        return this == FAILED || this == REFUNDED || this == CANCELLED;
    }

    public boolean canTransitionTo(PaymentStatus nextStatus) {
        if (nextStatus == null || nextStatus == this || terminal()) {
            return false;
        }
        return switch (this) {
            case PENDING -> nextStatus == PAID || nextStatus == FAILED || nextStatus == CANCELLED;
            case PAID -> nextStatus == REFUNDED;
            case FAILED, REFUNDED, CANCELLED -> false;
        };
    }
}
