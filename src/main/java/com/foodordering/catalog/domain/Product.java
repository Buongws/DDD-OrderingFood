package com.foodordering.catalog.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.Objects;

public class Product {

    public static final String CURRENCY = "VND";

    private final Long id;
    private final Long categoryId;
    private final String name;
    private final String description;
    private final BigDecimal basePrice;
    private final String imageUrl;
    private final boolean available;
    private final BigDecimal averageRating;
    private final int reviewCount;
    private final int ratingTotal;
    private final Instant createdAt;
    private final Instant updatedAt;

    public Product(
            Long id,
            Long categoryId,
            String name,
            String description,
            BigDecimal basePrice,
            String imageUrl,
            boolean available,
            Instant createdAt,
            Instant updatedAt
    ) {
        this(id, categoryId, name, description, basePrice, imageUrl, available, BigDecimal.ZERO, 0, 0, createdAt, updatedAt);
    }

    public Product(
            Long id,
            Long categoryId,
            String name,
            String description,
            BigDecimal basePrice,
            String imageUrl,
            boolean available,
            BigDecimal averageRating,
            int reviewCount,
            int ratingTotal,
            Instant createdAt,
            Instant updatedAt
    ) {
        this.id = id;
        this.categoryId = Objects.requireNonNull(categoryId, "categoryId must not be null");
        this.name = requireText(name, "name");
        this.description = normalizeOptionalText(description);
        this.basePrice = requirePositivePrice(basePrice);
        this.imageUrl = normalizeOptionalText(imageUrl);
        this.available = available;
        this.averageRating = normalizeAverageRating(averageRating);
        this.reviewCount = requireReviewCount(reviewCount);
        this.ratingTotal = requireRatingTotal(ratingTotal, this.reviewCount);
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt must not be null");
        this.updatedAt = Objects.requireNonNull(updatedAt, "updatedAt must not be null");
    }

    public static Product create(
            Long categoryId,
            String name,
            String description,
            BigDecimal basePrice,
            String imageUrl,
            boolean available
    ) {
        Instant now = Instant.now();
        return new Product(null, categoryId, name, description, basePrice, imageUrl, available, now, now);
    }

    public Product update(
            Long categoryId,
            String name,
            String description,
            BigDecimal basePrice,
            String imageUrl,
            boolean available
    ) {
        return new Product(
                id,
                categoryId,
                name,
                description,
                basePrice,
                imageUrl,
                available,
                averageRating,
                reviewCount,
                ratingTotal,
                createdAt,
                Instant.now()
        );
    }

    public Product deactivate() {
        return new Product(
                id,
                categoryId,
                name,
                description,
                basePrice,
                imageUrl,
                false,
                averageRating,
                reviewCount,
                ratingTotal,
                createdAt,
                Instant.now()
        );
    }

    public Product addRating(int rating) {
        if (rating < 1 || rating > 5) {
            throw new InvalidCatalogOperationException("Rating must be between 1 and 5");
        }
        int nextReviewCount = reviewCount + 1;
        int nextRatingTotal = ratingTotal + rating;
        BigDecimal nextAverage = BigDecimal.valueOf(nextRatingTotal)
                .divide(BigDecimal.valueOf(nextReviewCount), 2, RoundingMode.HALF_UP);
        return new Product(
                id,
                categoryId,
                name,
                description,
                basePrice,
                imageUrl,
                available,
                nextAverage,
                nextReviewCount,
                nextRatingTotal,
                createdAt,
                Instant.now()
        );
    }

    private static String requireText(String value, String fieldName) {
        String trimmed = Objects.requireNonNull(value, fieldName + " must not be null").trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException(fieldName + " must not be blank");
        }
        return trimmed;
    }

    private static String normalizeOptionalText(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private static BigDecimal requirePositivePrice(BigDecimal value) {
        BigDecimal price = Objects.requireNonNull(value, "basePrice must not be null");
        if (price.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidCatalogOperationException("Base price must be greater than zero VND");
        }
        return price;
    }

    private static BigDecimal normalizeAverageRating(BigDecimal value) {
        BigDecimal rating = value == null ? BigDecimal.ZERO : value;
        if (rating.compareTo(BigDecimal.ZERO) < 0 || rating.compareTo(BigDecimal.valueOf(5)) > 0) {
            throw new InvalidCatalogOperationException("Average rating must be between 0 and 5");
        }
        return rating.setScale(2, RoundingMode.HALF_UP);
    }

    private static int requireReviewCount(int value) {
        if (value < 0) {
            throw new InvalidCatalogOperationException("Review count must not be negative");
        }
        return value;
    }

    private static int requireRatingTotal(int value, int reviewCount) {
        if (value < 0) {
            throw new InvalidCatalogOperationException("Rating total must not be negative");
        }
        if (reviewCount == 0 && value != 0) {
            throw new InvalidCatalogOperationException("Rating total must be zero when review count is zero");
        }
        return value;
    }

    public Long id() {
        return id;
    }

    public Long categoryId() {
        return categoryId;
    }

    public String name() {
        return name;
    }

    public String description() {
        return description;
    }

    public BigDecimal basePrice() {
        return basePrice;
    }

    public String imageUrl() {
        return imageUrl;
    }

    public boolean available() {
        return available;
    }

    public BigDecimal averageRating() {
        return averageRating;
    }

    public int reviewCount() {
        return reviewCount;
    }

    public int ratingTotal() {
        return ratingTotal;
    }

    public Instant createdAt() {
        return createdAt;
    }

    public Instant updatedAt() {
        return updatedAt;
    }
}
