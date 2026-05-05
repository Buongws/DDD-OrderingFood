package com.foodordering.notification.infrastructure.persistence;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataNotificationRepository extends JpaRepository<NotificationEntity, Long> {

    Page<NotificationEntity> findAllByRecipientUserId(Long recipientUserId, Pageable pageable);

    Optional<NotificationEntity> findByIdAndRecipientUserId(Long id, Long recipientUserId);

    List<NotificationEntity> findAllByRecipientUserIdAndReadAtIsNull(Long recipientUserId);
}
