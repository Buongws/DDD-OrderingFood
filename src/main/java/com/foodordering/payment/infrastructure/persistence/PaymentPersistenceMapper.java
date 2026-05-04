package com.foodordering.payment.infrastructure.persistence;

import com.foodordering.payment.domain.Payment;
import org.springframework.stereotype.Component;

@Component
public class PaymentPersistenceMapper {

    PaymentEntity toEntity(Payment payment) {
        PaymentEntity entity = new PaymentEntity();
        entity.setId(payment.id());
        entity.setOrderId(payment.orderId());
        entity.setUserId(payment.userId());
        entity.setMethod(payment.method());
        entity.setStatus(payment.status());
        entity.setAmount(payment.amount());
        entity.setCreatedAt(payment.createdAt());
        entity.setUpdatedAt(payment.updatedAt());
        return entity;
    }

    Payment toDomain(PaymentEntity entity) {
        return new Payment(
                entity.getId(),
                entity.getOrderId(),
                entity.getUserId(),
                entity.getMethod(),
                entity.getStatus(),
                entity.getAmount(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }
}
