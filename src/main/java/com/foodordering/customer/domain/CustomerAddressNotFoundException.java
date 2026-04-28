package com.foodordering.customer.domain;

public class CustomerAddressNotFoundException extends RuntimeException {

    public CustomerAddressNotFoundException() {
        super("Address not found");
    }
}
