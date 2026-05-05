package com.foodordering.notification.infrastructure.persistence;

import com.foodordering.notification.domain.Notification;
import com.foodordering.notification.domain.NotificationRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

@Repository
public class JpaNotificationRepository implements NotificationRepository {

    private final SpringDataNotificationRepository springDataRepository;
    private final NotificationPersistenceMapper mapper;

    public JpaNotificationRepository(
            SpringDataNotificationRepository springDataRepository,
            NotificationPersistenceMapper mapper
    ) {
        this.springDataRepository = springDataRepository;
        this.mapper = mapper;
    }

    @Override
    public Page<Notification> findAllByRecipientUserId(Long recipientUserId, Pageable pageable) {
        return springDataRepository.findAllByRecipientUserId(recipientUserId, pageable).map(mapper::toDomain);
    }

    @Override
    public Optional<Notification> findByIdAndRecipientUserId(Long id, Long recipientUserId) {
        return springDataRepository.findByIdAndRecipientUserId(id, recipientUserId).map(mapper::toDomain);
    }

    @Override
    public List<Notification> findUnreadByRecipientUserId(Long recipientUserId) {
        return springDataRepository.findAllByRecipientUserIdAndReadAtIsNull(recipientUserId)
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public Notification save(Notification notification) {
        return mapper.toDomain(springDataRepository.save(mapper.toEntity(notification)));
    }

    @Override
    public List<Notification> saveAll(List<Notification> notifications) {
        return springDataRepository.saveAll(notifications.stream().map(mapper::toEntity).toList())
                .stream()
                .map(mapper::toDomain)
                .toList();
    }
}
