package com.foodordering.ordering.api.dto;

import com.foodordering.ordering.domain.OrderStatus;
import com.foodordering.payment.api.dto.PaymentResponse;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record OrderDetailResponse(
        Long id,
        Long userId,
        OrderStatus status,
        OrderAddressResponse address,
        List<OrderItemResponse> items,
        BigDecimal total,
        String currency,
        PaymentResponse payment,
        String customerNote,
        Instant createdAt,
        Instant updatedAt
) {
}
