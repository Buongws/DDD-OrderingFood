package com.foodordering.catalog.domain;

import java.time.Instant;
import java.util.Objects;

public class Category {

    private final Long id;
    private final String name;
    private final String description;
    private final int displayOrder;
    private final boolean active;
    private final Instant createdAt;
    private final Instant updatedAt;

    public Category(
            Long id,
            String name,
            String description,
            int displayOrder,
            boolean active,
            Instant createdAt,
            Instant updatedAt
    ) {
        this.id = id;
        this.name = requireText(name, "name");
        this.description = normalizeOptionalText(description);
        this.displayOrder = requireNonNegative(displayOrder);
        this.active = active;
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt must not be null");
        this.updatedAt = Objects.requireNonNull(updatedAt, "updatedAt must not be null");
    }

    public static Category create(String name, String description, int displayOrder, boolean active) {
        Instant now = Instant.now();
        return new Category(null, name, description, displayOrder, active, now, now);
    }

    public Category update(String name, String description, int displayOrder, boolean active) {
        return new Category(id, name, description, displayOrder, active, createdAt, Instant.now());
    }

    public Category deactivate() {
        return new Category(id, name, description, displayOrder, false, createdAt, Instant.now());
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

    private static int requireNonNegative(int value) {
        if (value < 0) {
            throw new InvalidCatalogOperationException("Display order must not be negative");
        }
        return value;
    }

    public Long id() {
        return id;
    }

    public String name() {
        return name;
    }

    public String description() {
        return description;
    }

    public int displayOrder() {
        return displayOrder;
    }

    public boolean active() {
        return active;
    }

    public Instant createdAt() {
        return createdAt;
    }

    public Instant updatedAt() {
        return updatedAt;
    }
}
