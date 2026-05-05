package com.foodordering.notification.application;

import com.foodordering.notification.domain.Notification;
import com.foodordering.ordering.domain.Order;
import org.springframework.data.domain.Page;

public interface NotificationService {

    Page<Notification> listCurrentUserNotifications(String email, int page, int size);

    Notification markRead(String email, Long notificationId);

    int markAllRead(String email);

    Notification notifyOrderStatusUpdated(Order order);

    Notification notifyOrderCancelled(Order order);
}
