package com.foodordering.catalog.domain;

import java.math.BigDecimal;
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
        this.id = id;
        this.categoryId = Objects.requireNonNull(categoryId, "categoryId must not be null");
        this.name = requireText(name, "name");
        this.description = normalizeOptionalText(description);
        this.basePrice = requirePositivePrice(basePrice);
        this.imageUrl = normalizeOptionalText(imageUrl);
        this.available = available;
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
        return new Product(id, categoryId, name, description, basePrice, imageUrl, available, createdAt, Instant.now());
    }

    public Product deactivate() {
        return new Product(id, categoryId, name, description, basePrice, imageUrl, false, createdAt, Instant.now());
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

    public Instant createdAt() {
        return createdAt;
    }

    public Instant updatedAt() {
        return updatedAt;
    }
}
