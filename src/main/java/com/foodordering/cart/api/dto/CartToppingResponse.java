package com.foodordering.cart.api.dto;

import java.math.BigDecimal;

public record CartToppingResponse(
        Long id,
        String name,
        BigDecimal additionalPrice,
        boolean required
) {
}
