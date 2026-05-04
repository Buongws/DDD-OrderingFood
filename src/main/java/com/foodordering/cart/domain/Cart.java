package com.foodordering.cart.domain;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

public class Cart {

    private final Long id;
    private final Long userId;
    private final List<CartItem> items;
    private final Instant createdAt;
    private final Instant updatedAt;

    public Cart(Long id, Long userId, List<CartItem> items, Instant createdAt, Instant updatedAt) {
        this.id = id;
        this.userId = Objects.requireNonNull(userId, "userId must not be null");
        this.items = List.copyOf(Objects.requireNonNull(items, "items must not be null"));
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt must not be null");
        this.updatedAt = Objects.requireNonNull(updatedAt, "updatedAt must not be null");
    }

    public static Cart create(Long userId) {
        Instant now = Instant.now();
        return new Cart(null, userId, List.of(), now, now);
    }

    public Cart addOrIncrementItem(Long productId, Long variantId, List<Long> toppingIds, int quantity) {
        CartItem newItem = CartItem.create(id, productId, variantId, toppingIds, quantity);
        List<CartItem> changedItems = new ArrayList<>(items);
        for (int index = 0; index < changedItems.size(); index++) {
            CartItem existingItem = changedItems.get(index);
            if (existingItem.hasSameSelectionAs(newItem)) {
                changedItems.set(index, existingItem.increment(quantity));
                return withItems(changedItems);
            }
        }
        changedItems.add(newItem);
        return withItems(changedItems);
    }

    public Cart updateItemQuantity(Long itemId, int quantity) {
        List<CartItem> changedItems = new ArrayList<>(items.size());
        boolean updated = false;
        for (CartItem item : items) {
            if (item.id().equals(itemId)) {
                changedItems.add(item.updateQuantity(quantity));
                updated = true;
            } else {
                changedItems.add(item);
            }
        }
        if (!updated) {
            throw new CartItemNotFoundException();
        }
        return withItems(changedItems);
    }

    public Cart removeItem(Long itemId) {
        List<CartItem> changedItems = items.stream()
                .filter(item -> !item.id().equals(itemId))
                .toList();
        if (changedItems.size() == items.size()) {
            throw new CartItemNotFoundException();
        }
        return withItems(changedItems);
    }

    public Cart clearItems() {
        return withItems(List.of());
    }

    private Cart withItems(List<CartItem> changedItems) {
        return new Cart(
                id,
                userId,
                changedItems.stream()
                        .sorted(Comparator.comparing(CartItem::createdAt).thenComparing(item -> item.id() == null ? 0L : item.id()))
                        .toList(),
                createdAt,
                Instant.now()
        );
    }

    public Long id() {
        return id;
    }

    public Long userId() {
        return userId;
    }

    public List<CartItem> items() {
        return items;
    }

    public Instant createdAt() {
        return createdAt;
    }

    public Instant updatedAt() {
        return updatedAt;
    }
}
