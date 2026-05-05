package com.foodordering.catalog.domain;

public class ProductVariantNotFoundException extends RuntimeException {

    public ProductVariantNotFoundException() {
        super("Product variant not found");
    }
}
