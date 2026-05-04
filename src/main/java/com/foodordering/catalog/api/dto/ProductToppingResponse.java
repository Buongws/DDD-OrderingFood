package com.foodordering.catalog.api.dto;

import java.math.BigDecimal;

public record ProductToppingResponse(
        Long id,
        Long productId,
        String name,
        BigDecimal additionalPrice,
        String currency,
        boolean required,
        boolean available,
        int displayOrder
) {
}
