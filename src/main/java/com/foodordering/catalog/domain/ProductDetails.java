package com.foodordering.catalog.domain;

import java.util.List;

public record ProductDetails(
        Product product,
        List<ProductVariant> variants,
        List<ProductTopping> toppings
) {
}
