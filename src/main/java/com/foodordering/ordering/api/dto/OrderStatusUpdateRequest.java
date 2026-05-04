package com.foodordering.ordering.api.dto;

import com.foodordering.ordering.domain.OrderStatus;
import jakarta.validation.constraints.NotNull;

public record OrderStatusUpdateRequest(
        @NotNull
        OrderStatus status
) {
}
