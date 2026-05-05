package com.foodordering.cart.api.mapper;

import com.foodordering.cart.api.dto.CartItemResponse;
import com.foodordering.cart.api.dto.CartResponse;
import com.foodordering.cart.api.dto.CartToppingResponse;
import com.foodordering.cart.domain.CartDetails;
import com.foodordering.cart.domain.CartItemDetails;
import com.foodordering.catalog.domain.Product;
import com.foodordering.catalog.domain.ProductTopping;
import com.foodordering.catalog.domain.ProductVariant;
import org.springframework.stereotype.Component;

@Component
public class CartApiMapper {

    public CartResponse toResponse(CartDetails cart) {
        return new CartResponse(
                cart.id(),
                cart.items().stream().map(this::toItemResponse).toList(),
                cart.total(),
                Product.CURRENCY
        );
    }

    private CartItemResponse toItemResponse(CartItemDetails details) {
        ProductVariant variant = details.variant();
        return new CartItemResponse(
                details.item().id(),
                details.product().id(),
                details.product().name(),
                variant == null ? null : variant.id(),
                variant == null ? null : variant.name(),
                details.toppings().stream().map(this::toToppingResponse).toList(),
                details.item().quantity(),
                details.unitPrice(),
                details.subtotal(),
                Product.CURRENCY
        );
    }

    private CartToppingResponse toToppingResponse(ProductTopping topping) {
        return new CartToppingResponse(
                topping.id(),
                topping.name(),
                topping.additionalPrice(),
                topping.required()
        );
    }
}
