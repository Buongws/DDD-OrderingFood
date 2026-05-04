package com.foodordering.promotion.domain;

public class InvalidCouponOperationException extends RuntimeException {

    public InvalidCouponOperationException(String message) {
        super(message);
    }
}
