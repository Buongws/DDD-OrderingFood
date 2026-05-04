package com.foodordering.cart.domain;

import java.math.BigDecimal;
import java.util.List;

public record CartDetails(
        Long id,
        Long userId,
        List<CartItemDetails> items,
        BigDecimal total
) {
}
