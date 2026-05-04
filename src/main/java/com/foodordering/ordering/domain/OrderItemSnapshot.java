package com.foodordering.ordering.domain;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

public class OrderItemSnapshot {

    private final Long id;
    private final Long productId;
    private final String productName;
    private final BigDecimal productBasePrice;
    private final Long variantId;
    private final String variantName;
    private final BigDecimal variantAdditionalPrice;
    private final List<OrderToppingSnapshot> toppings;
    private final int quantity;
    private final BigDecimal unitPrice;
    private final BigDecimal subtotal;

    public OrderItemSnapshot(
            Long id,
            Long productId,
            String productName,
            BigDecimal productBasePrice,
            Long variantId,
            String variantName,
            BigDecimal variantAdditionalPrice,
            List<OrderToppingSnapshot> toppings,
            int quantity,
            BigDecimal unitPrice,
            BigDecimal subtotal
    ) {
        this.id = id;
        this.productId = Objects.requireNonNull(productId, "productId must not be null");
        this.productName = requireText(productName, "productName");
        this.productBasePrice = requireMoney(productBasePrice, "productBasePrice");
        this.variantId = variantId;
        this.variantName = normalizeOptionalText(variantName);
        this.variantAdditionalPrice = variantAdditionalPrice == null ? BigDecimal.ZERO : requireMoney(variantAdditionalPrice, "variantAdditionalPrice");
        this.toppings = List.copyOf(Objects.requireNonNull(toppings, "toppings must not be null"));
        this.quantity = requirePositiveQuantity(quantity);
        this.unitPrice = requireMoney(unitPrice, "unitPrice");
        this.subtotal = requireMoney(subtotal, "subtotal");
    }

    private static String requireText(String value, String fieldName) {
        String trimmed = Objects.requireNonNull(value, fieldName + " must not be null").trim();
        if (trimmed.isEmpty()) {
            throw new InvalidOrderOperationException(fieldName + " must not be blank");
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

    private static BigDecimal requireMoney(BigDecimal value, String fieldName) {
        BigDecimal money = Objects.requireNonNull(value, fieldName + " must not be null");
        if (money.compareTo(BigDecimal.ZERO) < 0) {
            throw new InvalidOrderOperationException(fieldName + " must not be negative");
        }
        return money;
    }

    private static int requirePositiveQuantity(int quantity) {
        if (quantity < 1) {
            throw new InvalidOrderOperationException("Quantity must be positive");
        }
        return quantity;
    }

    public Long id() {
        return id;
    }

    public Long productId() {
        return productId;
    }

    public String productName() {
        return productName;
    }

    public BigDecimal productBasePrice() {
        return productBasePrice;
    }

    public Long variantId() {
        return variantId;
    }

    public String variantName() {
        return variantName;
    }

    public BigDecimal variantAdditionalPrice() {
        return variantAdditionalPrice;
    }

    public List<OrderToppingSnapshot> toppings() {
        return toppings;
    }

    public int quantity() {
        return quantity;
    }

    public BigDecimal unitPrice() {
        return unitPrice;
    }

    public BigDecimal subtotal() {
        return subtotal;
    }
}
