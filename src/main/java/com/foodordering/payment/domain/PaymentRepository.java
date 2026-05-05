package com.foodordering.payment.domain;

import java.util.Optional;

public interface PaymentRepository {

    Optional<Payment> findByOrderId(Long orderId);

    Payment save(Payment payment);
}
