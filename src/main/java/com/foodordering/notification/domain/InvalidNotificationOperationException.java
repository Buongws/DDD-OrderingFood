package com.foodordering.notification.domain;

public class InvalidNotificationOperationException extends RuntimeException {

    public InvalidNotificationOperationException(String message) {
        super(message);
    }
}
