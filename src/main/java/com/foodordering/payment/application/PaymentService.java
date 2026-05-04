package com.foodordering.payment.application;

import com.foodordering.payment.domain.Payment;
import com.foodordering.payment.domain.PaymentStatus;
import com.foodordering.payment.domain.PaymentSummary;
import java.math.BigDecimal;
import java.util.Optional;

public interface PaymentService {

    Payment createCodPayment(Long orderId, Long userId, BigDecimal amount);

    Optional<PaymentSummary> findSummaryByOrderId(Long orderId);

    Payment updateStatusForOrder(Long orderId, PaymentStatus status);

    Payment cancelPendingForOrder(Long orderId);

    Payment markPaidIfPending(Long orderId);
}
