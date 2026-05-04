package com.foodordering.catalog.api.dto;

import java.time.Instant;

public record CategoryResponse(
        Long id,
        String name,
        String description,
        int displayOrder,
        boolean active,
        Instant createdAt,
        Instant updatedAt
) {
}
