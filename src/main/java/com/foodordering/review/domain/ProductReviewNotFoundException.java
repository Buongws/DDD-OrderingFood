package com.foodordering.review.domain;

public class ProductReviewNotFoundException extends RuntimeException {

    public ProductReviewNotFoundException() {
        super("Product review not found");
    }
}
