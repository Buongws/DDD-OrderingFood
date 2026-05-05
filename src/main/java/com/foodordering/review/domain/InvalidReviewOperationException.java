package com.foodordering.review.domain;

public class InvalidReviewOperationException extends RuntimeException {

    public InvalidReviewOperationException(String message) {
        super(message);
    }
}
