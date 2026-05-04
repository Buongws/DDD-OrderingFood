package com.foodordering.ordering.api.dto;

import com.foodordering.ordering.domain.OrderStatus;
import java.math.BigDecimal;
import java.time.Instant;

public record OrderSummaryResponse(
        Long id,
        Long userId,
        OrderStatus status,
        int itemCount,
        BigDecimal total,
        String currency,
        Instant createdAt,
        Instant updatedAt
) {
}
