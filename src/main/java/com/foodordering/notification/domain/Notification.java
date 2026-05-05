package com.foodordering.notification.domain;

import java.time.Instant;
import java.util.Objects;

public class Notification {

    public static final int MAX_TITLE_LENGTH = 160;
    public static final int MAX_MESSAGE_LENGTH = 500;

    private final Long id;
    private final Long recipientUserId;
    private final NotificationType type;
    private final String title;
    private final String message;
    private final NotificationReferenceType referenceType;
    private final Long referenceId;
    private final Instant createdAt;
    private final Instant readAt;

    public Notification(
            Long id,
            Long recipientUserId,
            NotificationType type,
            String title,
            String message,
            NotificationReferenceType referenceType,
            Long referenceId,
            Instant createdAt,
            Instant readAt
    ) {
        this.id = id;
        this.recipientUserId = Objects.requireNonNull(recipientUserId, "recipientUserId must not be null");
        this.type = Objects.requireNonNull(type, "type must not be null");
        this.title = requireText(title, "title", MAX_TITLE_LENGTH);
        this.message = requireText(message, "message", MAX_MESSAGE_LENGTH);
        this.referenceType = referenceType;
        this.referenceId = referenceId;
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt must not be null");
        this.readAt = readAt;
    }

    public static Notification create(
            Long recipientUserId,
            NotificationType type,
            String title,
            String message,
            NotificationReferenceType referenceType,
            Long referenceId
    ) {
        return new Notification(
                null,
                recipientUserId,
                type,
                title,
                message,
                referenceType,
                referenceId,
                Instant.now(),
                null
        );
    }

    public Notification markRead() {
        if (readAt != null) {
            return this;
        }
        return new Notification(id, recipientUserId, type, title, message, referenceType, referenceId, createdAt, Instant.now());
    }

    private static String requireText(String value, String fieldName, int maxLength) {
        String trimmed = Objects.requireNonNull(value, fieldName + " must not be null").trim();
        if (trimmed.isEmpty()) {
            throw new InvalidNotificationOperationException(fieldName + " must not be blank");
        }
        if (trimmed.length() > maxLength) {
            throw new InvalidNotificationOperationException(fieldName + " must be " + maxLength + " characters or fewer");
        }
        return trimmed;
    }

    public Long id() {
        return id;
    }

    public Long recipientUserId() {
        return recipientUserId;
    }

    public NotificationType type() {
        return type;
    }

    public String title() {
        return title;
    }

    public String message() {
        return message;
    }

    public NotificationReferenceType referenceType() {
        return referenceType;
    }

    public Long referenceId() {
        return referenceId;
    }

    public boolean read() {
        return readAt != null;
    }

    public Instant createdAt() {
        return createdAt;
    }

    public Instant readAt() {
        return readAt;
    }
}
