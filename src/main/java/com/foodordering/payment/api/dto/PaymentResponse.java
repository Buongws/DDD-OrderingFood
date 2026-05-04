package com.foodordering.payment.api.dto;

import com.foodordering.payment.domain.PaymentMethod;
import com.foodordering.payment.domain.PaymentStatus;
import java.math.BigDecimal;

public record PaymentResponse(
        PaymentMethod method,
        PaymentStatus status,
        BigDecimal amount
) {
}
