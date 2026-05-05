package com.foodordering.analytics.api.dto;

import com.foodordering.ordering.domain.OrderStatus;

public record OrderStatusCountResponse(
        OrderStatus status,
        long count
) {
}
