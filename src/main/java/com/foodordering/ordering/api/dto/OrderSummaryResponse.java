package com.foodordering.ordering.api.dto;

import com.foodordering.ordering.domain.OrderStatus;
import com.foodordering.payment.api.dto.PaymentResponse;
import java.math.BigDecimal;
import java.time.Instant;

public record OrderSummaryResponse(
        Long id,
        Long userId,
        OrderStatus status,
        int itemCount,
        BigDecimal subtotalBeforeDiscount,
        BigDecimal discountAmount,
        BigDecimal finalTotal,
        Long couponId,
        String couponCode,
        String discountType,
        BigDecimal discountValue,
        BigDecimal total,
        String currency,
        PaymentResponse payment,
        Instant createdAt,
        Instant updatedAt
) {
}
