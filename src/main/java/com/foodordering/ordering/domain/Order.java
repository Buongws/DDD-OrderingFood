package com.foodordering.ordering.domain;

import com.foodordering.payment.domain.PaymentSummary;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Objects;

public class Order {

    private final Long id;
    private final Long userId;
    private final OrderStatus status;
    private final OrderAddressSnapshot address;
    private final List<OrderItemSnapshot> items;
    private final OrderDiscountSnapshot discount;
    private final BigDecimal total;
    private final String customerNote;
    private final Instant createdAt;
    private final Instant updatedAt;
    private final PaymentSummary payment;

    public Order(
            Long id,
            Long userId,
            OrderStatus status,
            OrderAddressSnapshot address,
            List<OrderItemSnapshot> items,
            BigDecimal total,
            String customerNote,
            Instant createdAt,
            Instant updatedAt
    ) {
        this(id, userId, status, address, items, null, total, customerNote, createdAt, updatedAt, null);
    }

    public Order(
            Long id,
            Long userId,
            OrderStatus status,
            OrderAddressSnapshot address,
            List<OrderItemSnapshot> items,
            OrderDiscountSnapshot discount,
            BigDecimal total,
            String customerNote,
            Instant createdAt,
            Instant updatedAt,
            PaymentSummary payment
    ) {
        this.id = id;
        this.userId = Objects.requireNonNull(userId, "userId must not be null");
        this.status = Objects.requireNonNull(status, "status must not be null");
        this.address = Objects.requireNonNull(address, "address must not be null");
        this.items = List.copyOf(Objects.requireNonNull(items, "items must not be null"));
        if (this.items.isEmpty()) {
            throw new InvalidOrderOperationException("Order must contain at least one item");
        }
        this.discount = discount;
        this.total = requireMoney(total);
        this.customerNote = normalizeOptionalText(customerNote);
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt must not be null");
        this.updatedAt = Objects.requireNonNull(updatedAt, "updatedAt must not be null");
        this.payment = payment;
    }

    public static Order create(Long userId, OrderAddressSnapshot address, List<OrderItemSnapshot> items, String customerNote) {
        return create(userId, address, items, customerNote, null);
    }

    public static Order create(
            Long userId,
            OrderAddressSnapshot address,
            List<OrderItemSnapshot> items,
            String customerNote,
            OrderDiscountSnapshot discount
    ) {
        Instant now = Instant.now();
        BigDecimal subtotal = items.stream()
                .map(OrderItemSnapshot::subtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal total = discount == null ? subtotal : discount.finalTotal();
        return new Order(null, userId, OrderStatus.PENDING, address, items, discount, total, customerNote, now, now, null);
    }

    public Order cancelByCustomer() {
        if (!status.canCustomerCancel()) {
            throw new InvalidOrderOperationException("Only pending orders can be cancelled by customers");
        }
        return withStatus(OrderStatus.CANCELLED);
    }

    public Order updateStatus(OrderStatus nextStatus) {
        if (!status.canTransitionTo(nextStatus)) {
            throw new InvalidOrderOperationException("Order status transition is not allowed");
        }
        return withStatus(nextStatus);
    }

    private Order withStatus(OrderStatus nextStatus) {
        return new Order(id, userId, nextStatus, address, items, discount, total, customerNote, createdAt, Instant.now(), payment);
    }

    public Order withPayment(PaymentSummary payment) {
        return new Order(id, userId, status, address, items, discount, total, customerNote, createdAt, updatedAt, payment);
    }

    private static BigDecimal requireMoney(BigDecimal value) {
        BigDecimal money = Objects.requireNonNull(value, "total must not be null");
        if (money.compareTo(BigDecimal.ZERO) < 0) {
            throw new InvalidOrderOperationException("Order total must not be negative");
        }
        return money;
    }

    private static String normalizeOptionalText(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    public Long id() {
        return id;
    }

    public Long userId() {
        return userId;
    }

    public OrderStatus status() {
        return status;
    }

    public OrderAddressSnapshot address() {
        return address;
    }

    public List<OrderItemSnapshot> items() {
        return items;
    }

    public OrderDiscountSnapshot discount() {
        return discount;
    }

    public BigDecimal subtotalBeforeDiscount() {
        if (discount != null) {
            return discount.subtotalBeforeDiscount();
        }
        return total;
    }

    public BigDecimal discountAmount() {
        if (discount != null) {
            return discount.discountAmount();
        }
        return BigDecimal.ZERO;
    }

    public BigDecimal total() {
        return total;
    }

    public String customerNote() {
        return customerNote;
    }

    public Instant createdAt() {
        return createdAt;
    }

    public Instant updatedAt() {
        return updatedAt;
    }

    public PaymentSummary payment() {
        return payment;
    }
}
