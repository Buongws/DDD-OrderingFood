package com.foodordering.cart.domain;

import com.foodordering.catalog.domain.Product;
import com.foodordering.catalog.domain.ProductTopping;
import com.foodordering.catalog.domain.ProductVariant;
import java.math.BigDecimal;
import java.util.List;

public record CartItemDetails(
        CartItem item,
        Product product,
        ProductVariant variant,
        List<ProductTopping> toppings,
        BigDecimal unitPrice,
        BigDecimal subtotal
) {
}
