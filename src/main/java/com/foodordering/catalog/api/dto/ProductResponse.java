package com.foodordering.catalog.api.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record ProductResponse(
        Long id,
        Long categoryId,
        String name,
        String description,
        BigDecimal basePrice,
        String currency,
        String imageUrl,
        boolean available,
        BigDecimal averageRating,
        int reviewCount,
        Instant createdAt,
        Instant updatedAt
) {
}
