package com.foodordering.ordering.api.mapper;

import com.foodordering.catalog.domain.Product;
import com.foodordering.ordering.api.dto.OrderAddressResponse;
import com.foodordering.ordering.api.dto.OrderDetailResponse;
import com.foodordering.ordering.api.dto.OrderItemResponse;
import com.foodordering.ordering.api.dto.OrderSummaryResponse;
import com.foodordering.ordering.api.dto.OrderToppingResponse;
import com.foodordering.ordering.domain.Order;
import com.foodordering.ordering.domain.OrderAddressSnapshot;
import com.foodordering.ordering.domain.OrderItemSnapshot;
import com.foodordering.ordering.domain.OrderToppingSnapshot;
import com.foodordering.payment.api.mapper.PaymentApiMapper;
import org.springframework.stereotype.Component;

@Component
public class OrderApiMapper {

    private final PaymentApiMapper paymentMapper;

    public OrderApiMapper(PaymentApiMapper paymentMapper) {
        this.paymentMapper = paymentMapper;
    }

    public OrderSummaryResponse toSummaryResponse(Order order) {
        return new OrderSummaryResponse(
                order.id(),
                order.userId(),
                order.status(),
                order.items().size(),
                order.subtotalBeforeDiscount(),
                order.discountAmount(),
                order.total(),
                order.discount() == null ? null : order.discount().couponId(),
                order.discount() == null ? null : order.discount().couponCode(),
                order.discount() == null ? null : order.discount().discountType(),
                order.discount() == null ? null : order.discount().discountValue(),
                order.total(),
                Product.CURRENCY,
                paymentMapper.toResponse(order.payment()),
                order.createdAt(),
                order.updatedAt()
        );
    }

    public OrderDetailResponse toDetailResponse(Order order) {
        return new OrderDetailResponse(
                order.id(),
                order.userId(),
                order.status(),
                toAddressResponse(order.address()),
                order.items().stream().map(this::toItemResponse).toList(),
                order.subtotalBeforeDiscount(),
                order.discountAmount(),
                order.total(),
                order.discount() == null ? null : order.discount().couponId(),
                order.discount() == null ? null : order.discount().couponCode(),
                order.discount() == null ? null : order.discount().discountType(),
                order.discount() == null ? null : order.discount().discountValue(),
                order.total(),
                Product.CURRENCY,
                paymentMapper.toResponse(order.payment()),
                order.customerNote(),
                order.createdAt(),
                order.updatedAt()
        );
    }

    private OrderAddressResponse toAddressResponse(OrderAddressSnapshot address) {
        return new OrderAddressResponse(
                address.addressId(),
                address.recipientName(),
                address.phoneNumber(),
                address.streetAddress(),
                address.ward(),
                address.district(),
                address.city(),
                address.latitude(),
                address.longitude()
        );
    }

    private OrderItemResponse toItemResponse(OrderItemSnapshot item) {
        return new OrderItemResponse(
                item.id(),
                item.productId(),
                item.productName(),
                item.productBasePrice(),
                item.variantId(),
                item.variantName(),
                item.variantAdditionalPrice(),
                item.toppings().stream().map(this::toToppingResponse).toList(),
                item.quantity(),
                item.unitPrice(),
                item.subtotal(),
                Product.CURRENCY
        );
    }

    private OrderToppingResponse toToppingResponse(OrderToppingSnapshot topping) {
        return new OrderToppingResponse(
                topping.toppingId(),
                topping.toppingName(),
                topping.additionalPrice()
        );
    }
}
