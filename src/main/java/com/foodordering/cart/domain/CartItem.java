package com.foodordering.cart.domain;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

public class CartItem {

    private final Long id;
    private final Long cartId;
    private final Long productId;
    private final Long variantId;
    private final List<Long> toppingIds;
    private final int quantity;
    private final Instant createdAt;
    private final Instant updatedAt;

    public CartItem(
            Long id,
            Long cartId,
            Long productId,
            Long variantId,
            List<Long> toppingIds,
            int quantity,
            Instant createdAt,
            Instant updatedAt
    ) {
        this.id = id;
        this.cartId = cartId;
        this.productId = Objects.requireNonNull(productId, "productId must not be null");
        this.variantId = variantId;
        this.toppingIds = normalizeToppingIds(toppingIds);
        this.quantity = requirePositiveQuantity(quantity);
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt must not be null");
        this.updatedAt = Objects.requireNonNull(updatedAt, "updatedAt must not be null");
    }

    public static CartItem create(Long cartId, Long productId, Long variantId, List<Long> toppingIds, int quantity) {
        Instant now = Instant.now();
        return new CartItem(null, cartId, productId, variantId, toppingIds, quantity, now, now);
    }

    public CartItem updateQuantity(int quantity) {
        return new CartItem(id, cartId, productId, variantId, toppingIds, quantity, createdAt, Instant.now());
    }

    public CartItem increment(int quantity) {
        return updateQuantity(this.quantity + requirePositiveQuantity(quantity));
    }

    boolean hasSameSelectionAs(CartItem other) {
        return productId.equals(other.productId)
                && Objects.equals(variantId, other.variantId)
                && toppingIds.equals(other.toppingIds);
    }

    private static List<Long> normalizeToppingIds(List<Long> toppingIds) {
        if (toppingIds == null) {
            return List.of();
        }
        return toppingIds.stream()
                .filter(Objects::nonNull)
                .distinct()
                .sorted(Comparator.naturalOrder())
                .toList();
    }

    private static int requirePositiveQuantity(int quantity) {
        if (quantity < 1) {
            throw new InvalidCartOperationException("Quantity must be positive");
        }
        return quantity;
    }

    public Long id() {
        return id;
    }

    public Long cartId() {
        return cartId;
    }

    public Long productId() {
        return productId;
    }

    public Long variantId() {
        return variantId;
    }

    public List<Long> toppingIds() {
        return toppingIds;
    }

    public int quantity() {
        return quantity;
    }

    public Instant createdAt() {
        return createdAt;
    }

    public Instant updatedAt() {
        return updatedAt;
    }
}
