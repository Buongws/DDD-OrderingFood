package com.foodordering.catalog.domain;

import java.math.BigDecimal;
import java.util.Objects;

public class ProductTopping {

    private final Long id;
    private final Long productId;
    private final String name;
    private final BigDecimal additionalPrice;
    private final boolean required;
    private final boolean available;
    private final int displayOrder;

    public ProductTopping(
            Long id,
            Long productId,
            String name,
            BigDecimal additionalPrice,
            boolean required,
            boolean available,
            int displayOrder
    ) {
        this.id = id;
        this.productId = Objects.requireNonNull(productId, "productId must not be null");
        this.name = requireText(name, "name");
        this.additionalPrice = ProductVariant.requireNonNegativePrice(additionalPrice);
        this.required = required;
        this.available = available;
        this.displayOrder = requireNonNegative(displayOrder);
    }

    public static ProductTopping create(
            Long productId,
            String name,
            BigDecimal additionalPrice,
            boolean required,
            boolean available,
            int displayOrder
    ) {
        return new ProductTopping(null, productId, name, additionalPrice, required, available, displayOrder);
    }

    public ProductTopping update(
            String name,
            BigDecimal additionalPrice,
            boolean required,
            boolean available,
            int displayOrder
    ) {
        return new ProductTopping(id, productId, name, additionalPrice, required, available, displayOrder);
    }

    public ProductTopping deactivate() {
        return new ProductTopping(id, productId, name, additionalPrice, required, false, displayOrder);
    }

    private static String requireText(String value, String fieldName) {
        String trimmed = Objects.requireNonNull(value, fieldName + " must not be null").trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException(fieldName + " must not be blank");
        }
        return trimmed;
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

    public boolean required() {
        return required;
    }

    public boolean available() {
        return available;
    }

    public int displayOrder() {
        return displayOrder;
    }
}
