package com.foodordering.ordering.api.dto;

import java.math.BigDecimal;
import java.util.List;

public record OrderItemResponse(
        Long id,
        Long productId,
        String productName,
        BigDecimal productBasePrice,
        Long variantId,
        String variantName,
        BigDecimal variantAdditionalPrice,
        List<OrderToppingResponse> toppings,
        int quantity,
        BigDecimal unitPrice,
        BigDecimal subtotal,
        String currency
) {
}
