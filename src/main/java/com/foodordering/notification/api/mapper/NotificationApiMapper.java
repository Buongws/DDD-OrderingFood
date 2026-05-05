package com.foodordering.notification.api.mapper;

import com.foodordering.notification.api.dto.NotificationResponse;
import com.foodordering.notification.domain.Notification;
import org.springframework.stereotype.Component;

@Component
public class NotificationApiMapper {

    public NotificationResponse toResponse(Notification notification) {
        return new NotificationResponse(
                notification.id(),
                notification.type(),
                notification.title(),
                notification.message(),
                notification.referenceType(),
                notification.referenceId(),
                notification.read(),
                notification.createdAt(),
                notification.readAt()
        );
    }
}
