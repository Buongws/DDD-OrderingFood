package com.foodordering.notification.api.dto;

import com.foodordering.notification.domain.NotificationReferenceType;
import com.foodordering.notification.domain.NotificationType;
import java.time.Instant;

public record NotificationResponse(
        Long id,
        NotificationType type,
        String title,
        String message,
        NotificationReferenceType referenceType,
        Long referenceId,
        boolean read,
        Instant createdAt,
        Instant readAt
) {
}
