package com.foodordering.ordering.domain;

public enum OrderStatus {
    PENDING,
    CONFIRMED,
    PREPARING,
    SHIPPING,
    COMPLETED,
    CANCELLED;

    public boolean terminal() {
        return this == COMPLETED || this == CANCELLED;
    }

    public boolean canCustomerCancel() {
        return this == PENDING;
    }

    public boolean canTransitionTo(OrderStatus nextStatus) {
        if (nextStatus == null || terminal()) {
            return false;
        }
        if (nextStatus == CANCELLED) {
            return !terminal();
        }
        return switch (this) {
            case PENDING -> nextStatus == CONFIRMED;
            case CONFIRMED -> nextStatus == PREPARING;
            case PREPARING -> nextStatus == SHIPPING;
            case SHIPPING -> nextStatus == COMPLETED;
            case COMPLETED, CANCELLED -> false;
        };
    }
}
