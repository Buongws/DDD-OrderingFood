package com.foodordering.notification.application.impl;

import com.foodordering.identity.domain.User;
import com.foodordering.identity.domain.UserNotFoundException;
import com.foodordering.identity.domain.UserRepository;
import com.foodordering.notification.application.NotificationService;
import com.foodordering.notification.domain.Notification;
import com.foodordering.notification.domain.NotificationNotFoundException;
import com.foodordering.notification.domain.NotificationReferenceType;
import com.foodordering.notification.domain.NotificationRepository;
import com.foodordering.notification.domain.NotificationType;
import com.foodordering.ordering.domain.Order;
import com.foodordering.shared.util.EmailNormalizer;
import com.foodordering.shared.util.PageableFactory;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class NotificationServiceImpl implements NotificationService {

    private static final Sort NOTIFICATION_SORT = Sort.by(
            Sort.Order.desc("createdAt"),
            Sort.Order.desc("id")
    );

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    public NotificationServiceImpl(NotificationRepository notificationRepository, UserRepository userRepository) {
        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Notification> listCurrentUserNotifications(String email, int page, int size) {
        User user = currentUser(email);
        return notificationRepository.findAllByRecipientUserId(
                user.id(),
                PageableFactory.create(page, size, NOTIFICATION_SORT)
        );
    }

    @Override
    @Transactional
    public Notification markRead(String email, Long notificationId) {
        User user = currentUser(email);
        Notification notification = notificationRepository.findByIdAndRecipientUserId(notificationId, user.id())
                .orElseThrow(NotificationNotFoundException::new);
        return notificationRepository.save(notification.markRead());
    }

    @Override
    @Transactional
    public int markAllRead(String email) {
        User user = currentUser(email);
        List<Notification> unreadNotifications = notificationRepository.findUnreadByRecipientUserId(user.id());
        notificationRepository.saveAll(unreadNotifications.stream().map(Notification::markRead).toList());
        return unreadNotifications.size();
    }

    @Override
    @Transactional
    public Notification notifyOrderStatusUpdated(Order order) {
        return notificationRepository.save(Notification.create(
                order.userId(),
                NotificationType.ORDER_STATUS_UPDATED,
                "Order status updated",
                "Your order #" + order.id() + " is now " + order.status().name() + ".",
                NotificationReferenceType.ORDER,
                order.id()
        ));
    }

    @Override
    @Transactional
    public Notification notifyOrderCancelled(Order order) {
        return notificationRepository.save(Notification.create(
                order.userId(),
                NotificationType.ORDER_CANCELLED,
                "Order cancelled",
                "Your order #" + order.id() + " has been cancelled.",
                NotificationReferenceType.ORDER,
                order.id()
        ));
    }

    private User currentUser(String email) {
        return userRepository.findByEmail(EmailNormalizer.normalize(email))
                .orElseThrow(() -> new UserNotFoundException(email));
    }
}
