package com.foodordering.promotion.domain;

public class CouponNotFoundException extends RuntimeException {

    public CouponNotFoundException() {
        super("Coupon not found");
    }
}
