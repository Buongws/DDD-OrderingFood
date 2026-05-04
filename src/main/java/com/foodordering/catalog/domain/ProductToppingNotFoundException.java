package com.foodordering.catalog.domain;

public class ProductToppingNotFoundException extends RuntimeException {

    public ProductToppingNotFoundException() {
        super("Product topping not found");
    }
}
