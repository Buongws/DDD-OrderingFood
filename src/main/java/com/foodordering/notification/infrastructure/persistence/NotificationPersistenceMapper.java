package com.foodordering.notification.infrastructure.persistence;

import com.foodordering.notification.domain.Notification;
import org.springframework.stereotype.Component;

@Component
public class NotificationPersistenceMapper {

    NotificationEntity toEntity(Notification notification) {
        NotificationEntity entity = new NotificationEntity();
        entity.setId(notification.id());
        entity.setRecipientUserId(notification.recipientUserId());
        entity.setType(notification.type());
        entity.setTitle(notification.title());
        entity.setMessage(notification.message());
        entity.setReferenceType(notification.referenceType());
        entity.setReferenceId(notification.referenceId());
        entity.setCreatedAt(notification.createdAt());
        entity.setReadAt(notification.readAt());
        return entity;
    }

    Notification toDomain(NotificationEntity entity) {
        return new Notification(
                entity.getId(),
                entity.getRecipientUserId(),
                entity.getType(),
                entity.getTitle(),
                entity.getMessage(),
                entity.getReferenceType(),
                entity.getReferenceId(),
                entity.getCreatedAt(),
                entity.getReadAt()
        );
    }
}
