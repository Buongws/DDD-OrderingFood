package com.foodordering.notification.domain;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface NotificationRepository {

    Page<Notification> findAllByRecipientUserId(Long recipientUserId, Pageable pageable);

    Optional<Notification> findByIdAndRecipientUserId(Long id, Long recipientUserId);

    List<Notification> findUnreadByRecipientUserId(Long recipientUserId);

    Notification save(Notification notification);

    List<Notification> saveAll(List<Notification> notifications);
}
