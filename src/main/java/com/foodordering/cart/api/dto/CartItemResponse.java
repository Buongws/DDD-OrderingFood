package com.foodordering.cart.api.dto;

import java.math.BigDecimal;
import java.util.List;

public record CartItemResponse(
        Long id,
        Long productId,
        String productName,
        Long variantId,
        String variantName,
        List<CartToppingResponse> toppings,
        int quantity,
        BigDecimal unitPrice,
        BigDecimal subtotal,
        String currency
) {
}
