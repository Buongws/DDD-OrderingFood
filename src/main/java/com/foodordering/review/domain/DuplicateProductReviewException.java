package com.foodordering.review.domain;

public class DuplicateProductReviewException extends RuntimeException {

    public DuplicateProductReviewException() {
        super("Product has already been reviewed by this customer");
    }
}
