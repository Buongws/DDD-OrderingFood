package com.foodordering.analytics.application.dto;

import com.foodordering.ordering.domain.OrderStatus;

public record OrderStatusCount(
        OrderStatus status,
        long count
) {
}
