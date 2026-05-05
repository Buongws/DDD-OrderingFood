package com.foodordering.review.domain;

import java.time.Instant;
import java.util.Objects;

public class ProductReview {

    public static final int MIN_RATING = 1;
    public static final int MAX_RATING = 5;
    public static final int MAX_COMMENT_LENGTH = 1000;

    private final Long id;
    private final Long productId;
    private final Long userId;
    private final String reviewerName;
    private final int rating;
    private final String comment;
    private final Instant createdAt;
    private final Instant updatedAt;

    public ProductReview(
            Long id,
            Long productId,
            Long userId,
            String reviewerName,
            int rating,
            String comment,
            Instant createdAt,
            Instant updatedAt
    ) {
        this.id = id;
        this.productId = Objects.requireNonNull(productId, "productId must not be null");
        this.userId = Objects.requireNonNull(userId, "userId must not be null");
        this.reviewerName = requireText(reviewerName, "reviewerName");
        this.rating = requireRating(rating);
        this.comment = normalizeOptionalComment(comment);
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt must not be null");
        this.updatedAt = Objects.requireNonNull(updatedAt, "updatedAt must not be null");
    }

    public static ProductReview create(Long productId, Long userId, String reviewerName, int rating, String comment) {
        Instant now = Instant.now();
        return new ProductReview(null, productId, userId, reviewerName, rating, comment, now, now);
    }

    private static int requireRating(int rating) {
        if (rating < MIN_RATING || rating > MAX_RATING) {
            throw new InvalidReviewOperationException("Rating must be between 1 and 5");
        }
        return rating;
    }

    private static String requireText(String value, String fieldName) {
        String trimmed = Objects.requireNonNull(value, fieldName + " must not be null").trim();
        if (trimmed.isEmpty()) {
            throw new InvalidReviewOperationException(fieldName + " must not be blank");
        }
        return trimmed;
    }

    private static String normalizeOptionalComment(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        if (trimmed.isEmpty()) {
            return null;
        }
        if (trimmed.length() > MAX_COMMENT_LENGTH) {
            throw new InvalidReviewOperationException("Review comment must be 1000 characters or fewer");
        }
        return trimmed;
    }

    public Long id() {
        return id;
    }

    public Long productId() {
        return productId;
    }

    public Long userId() {
        return userId;
    }

    public String reviewerName() {
        return reviewerName;
    }

    public int rating() {
        return rating;
    }

    public String comment() {
        return comment;
    }

    public Instant createdAt() {
        return createdAt;
    }

    public Instant updatedAt() {
        return updatedAt;
    }
}
