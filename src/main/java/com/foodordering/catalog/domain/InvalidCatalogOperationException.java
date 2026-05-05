package com.foodordering.catalog.domain;

public class InvalidCatalogOperationException extends RuntimeException {

    public InvalidCatalogOperationException(String message) {
        super(message);
    }
}
