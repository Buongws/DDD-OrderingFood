package com.foodordering.ordering.infrastructure.persistence;

import com.foodordering.ordering.domain.Order;
import com.foodordering.ordering.domain.OrderAddressSnapshot;
import com.foodordering.ordering.domain.OrderItemSnapshot;
import com.foodordering.ordering.domain.OrderToppingSnapshot;
import org.springframework.stereotype.Component;

@Component
public class OrderPersistenceMapper {

    OrderEntity toEntity(Order order) {
        OrderEntity entity = new OrderEntity();
        entity.setId(order.id());
        entity.setUserId(order.userId());
        entity.setStatus(order.status());
        entity.setAddressId(order.address().addressId());
        entity.setRecipientName(order.address().recipientName());
        entity.setPhoneNumber(order.address().phoneNumber());
        entity.setStreetAddress(order.address().streetAddress());
        entity.setWard(order.address().ward());
        entity.setDistrict(order.address().district());
        entity.setCity(order.address().city());
        entity.setLatitude(order.address().latitude());
        entity.setLongitude(order.address().longitude());
        entity.replaceItems(order.items().stream().map(this::toItemEntity).toList());
        entity.setTotal(order.total());
        entity.setCustomerNote(order.customerNote());
        entity.setCreatedAt(order.createdAt());
        entity.setUpdatedAt(order.updatedAt());
        return entity;
    }

    Order toDomain(OrderEntity entity) {
        return new Order(
                entity.getId(),
                entity.getUserId(),
                entity.getStatus(),
                new OrderAddressSnapshot(
                        entity.getAddressId(),
                        entity.getRecipientName(),
                        entity.getPhoneNumber(),
                        entity.getStreetAddress(),
                        entity.getWard(),
                        entity.getDistrict(),
                        entity.getCity(),
                        entity.getLatitude(),
                        entity.getLongitude()
                ),
                entity.getItems().stream().map(this::toItemDomain).toList(),
                entity.getTotal(),
                entity.getCustomerNote(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }

    private OrderItemEntity toItemEntity(OrderItemSnapshot item) {
        OrderItemEntity entity = new OrderItemEntity();
        entity.setId(item.id());
        entity.setProductId(item.productId());
        entity.setProductName(item.productName());
        entity.setProductBasePrice(item.productBasePrice());
        entity.setVariantId(item.variantId());
        entity.setVariantName(item.variantName());
        entity.setVariantAdditionalPrice(item.variantAdditionalPrice());
        entity.setToppings(item.toppings().stream().map(this::toToppingEntity).toList());
        entity.setQuantity(item.quantity());
        entity.setUnitPrice(item.unitPrice());
        entity.setSubtotal(item.subtotal());
        return entity;
    }

    private OrderItemSnapshot toItemDomain(OrderItemEntity entity) {
        return new OrderItemSnapshot(
                entity.getId(),
                entity.getProductId(),
                entity.getProductName(),
                entity.getProductBasePrice(),
                entity.getVariantId(),
                entity.getVariantName(),
                entity.getVariantAdditionalPrice(),
                entity.getToppings().stream().map(this::toToppingDomain).toList(),
                entity.getQuantity(),
                entity.getUnitPrice(),
                entity.getSubtotal()
        );
    }

    private OrderToppingSnapshotEmbeddable toToppingEntity(OrderToppingSnapshot topping) {
        OrderToppingSnapshotEmbeddable entity = new OrderToppingSnapshotEmbeddable();
        entity.setToppingId(topping.toppingId());
        entity.setToppingName(topping.toppingName());
        entity.setAdditionalPrice(topping.additionalPrice());
        return entity;
    }

    private OrderToppingSnapshot toToppingDomain(OrderToppingSnapshotEmbeddable entity) {
        return new OrderToppingSnapshot(
                entity.getToppingId(),
                entity.getToppingName(),
                entity.getAdditionalPrice()
        );
    }
}
