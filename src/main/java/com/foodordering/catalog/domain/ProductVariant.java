package com.foodordering.catalog.domain;

import java.math.BigDecimal;
import java.util.Objects;

public class ProductVariant {

    private final Long id;
    private final Long productId;
    private final String name;
    private final BigDecimal additionalPrice;
    private final boolean available;
    private final int displayOrder;

    public ProductVariant(
            Long id,
            Long productId,
            String name,
            BigDecimal additionalPrice,
            boolean available,
            int displayOrder
    ) {
        this.id = id;
        this.productId = Objects.requireNonNull(productId, "productId must not be null");
        this.name = requireText(name, "name");
        this.additionalPrice = requireNonNegativePrice(additionalPrice);
        this.available = available;
        this.displayOrder = requireNonNegative(displayOrder);
    }

    public static ProductVariant create(
            Long productId,
            String name,
            BigDecimal additionalPrice,
            boolean available,
            int displayOrder
    ) {
        return new ProductVariant(null, productId, name, additionalPrice, available, displayOrder);
    }

    public ProductVariant update(String name, BigDecimal additionalPrice, boolean available, int displayOrder) {
        return new ProductVariant(id, productId, name, additionalPrice, available, displayOrder);
    }

    public ProductVariant deactivate() {
        return new ProductVariant(id, productId, name, additionalPrice, false, displayOrder);
    }

    private static String requireText(String value, String fieldName) {
        String trimmed = Objects.requireNonNull(value, fieldName + " must not be null").trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException(fieldName + " must not be blank");
        }
        return trimmed;
    }

    static BigDecimal requireNonNegativePrice(BigDecimal value) {
        BigDecimal price = Objects.requireNonNull(value, "additionalPrice must not be null");
        if (price.compareTo(BigDecimal.ZERO) < 0) {
            throw new InvalidCatalogOperationException("Additional price must not be negative VND");
        }
        return price;
    }

    private static int requireNonNegative(int value) {
        if (value < 0) {
            throw new InvalidCatalogOperationException("Display order must not be negative");
        }
        return value;
    }

    public Long id() {
        return id;
    }

    public Long productId() {
        return productId;
    }

    public String name() {
        return name;
    }

    public BigDecimal additionalPrice() {
        return additionalPrice;
    }

    public boolean available() {
        return available;
    }

    public int displayOrder() {
        return displayOrder;
    }
}
