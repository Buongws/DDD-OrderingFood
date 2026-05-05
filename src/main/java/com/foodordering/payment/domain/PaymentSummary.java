package com.foodordering.payment.domain;

import java.math.BigDecimal;

public record PaymentSummary(
        PaymentMethod method,
        PaymentStatus status,
        BigDecimal amount
) {
}
