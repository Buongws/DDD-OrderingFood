package com.foodordering.catalog.api.dto;

import java.math.BigDecimal;

public record ProductVariantResponse(
        Long id,
        Long productId,
        String name,
        BigDecimal additionalPrice,
        String currency,
        boolean available,
        int displayOrder
) {
}
