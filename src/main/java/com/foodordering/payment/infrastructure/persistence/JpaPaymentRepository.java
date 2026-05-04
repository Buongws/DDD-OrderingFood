package com.foodordering.payment.infrastructure.persistence;

import com.foodordering.payment.domain.Payment;
import com.foodordering.payment.domain.PaymentRepository;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
public class JpaPaymentRepository implements PaymentRepository {

    private final SpringDataPaymentRepository springDataRepository;
    private final PaymentPersistenceMapper mapper;

    public JpaPaymentRepository(SpringDataPaymentRepository springDataRepository, PaymentPersistenceMapper mapper) {
        this.springDataRepository = springDataRepository;
        this.mapper = mapper;
    }

    @Override
    public Optional<Payment> findByOrderId(Long orderId) {
        return springDataRepository.findByOrderId(orderId).map(mapper::toDomain);
    }

    @Override
    public Payment save(Payment payment) {
        return mapper.toDomain(springDataRepository.save(mapper.toEntity(payment)));
    }
}
