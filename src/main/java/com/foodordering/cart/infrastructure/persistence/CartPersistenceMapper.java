package com.foodordering.cart.infrastructure.persistence;

import com.foodordering.cart.domain.Cart;
import com.foodordering.cart.domain.CartItem;
import org.springframework.stereotype.Component;

@Component
public class CartPersistenceMapper {

    CartEntity toEntity(Cart cart) {
        CartEntity entity = new CartEntity();
        entity.setId(cart.id());
        entity.setUserId(cart.userId());
        entity.setCreatedAt(cart.createdAt());
        entity.setUpdatedAt(cart.updatedAt());
        entity.replaceItems(cart.items().stream()
                .map(this::toItemEntity)
                .toList());
        return entity;
    }

    Cart toDomain(CartEntity entity) {
        return new Cart(
                entity.getId(),
                entity.getUserId(),
                entity.getItems().stream().map(this::toItemDomain).toList(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }

    private CartItemEntity toItemEntity(CartItem item) {
        CartItemEntity entity = new CartItemEntity();
        entity.setId(item.id());
        entity.setProductId(item.productId());
        entity.setVariantId(item.variantId());
        entity.setToppingIds(item.toppingIds());
        entity.setQuantity(item.quantity());
        entity.setCreatedAt(item.createdAt());
        entity.setUpdatedAt(item.updatedAt());
        return entity;
    }

    private CartItem toItemDomain(CartItemEntity entity) {
        return new CartItem(
                entity.getId(),
                entity.getCart().getId(),
                entity.getProductId(),
                entity.getVariantId(),
                entity.getToppingIds(),
                entity.getQuantity(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }
}
