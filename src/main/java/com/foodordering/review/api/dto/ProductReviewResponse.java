package com.foodordering.review.api.dto;

import java.time.Instant;

public record ProductReviewResponse(
        Long id,
        Long productId,
        Long userId,
        String reviewerName,
        int rating,
        String comment,
        Instant createdAt,
        Instant updatedAt
) {
}
