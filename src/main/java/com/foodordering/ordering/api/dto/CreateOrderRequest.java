package com.foodordering.ordering.api.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateOrderRequest(
        @NotNull
        Long addressId,

        @Size(max = 500)
        String customerNote,

        @Size(max = 60)
        String couponCode
) {
}
