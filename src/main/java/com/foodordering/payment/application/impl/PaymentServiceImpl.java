package com.foodordering.payment.application.impl;

import com.foodordering.payment.application.PaymentService;
import com.foodordering.payment.domain.Payment;
import com.foodordering.payment.domain.PaymentNotFoundException;
import com.foodordering.payment.domain.PaymentRepository;
import com.foodordering.payment.domain.PaymentStatus;
import com.foodordering.payment.domain.PaymentSummary;
import java.math.BigDecimal;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;

    public PaymentServiceImpl(PaymentRepository paymentRepository) {
        this.paymentRepository = paymentRepository;
    }

    @Override
    @Transactional
    public Payment createCodPayment(Long orderId, Long userId, BigDecimal amount) {
        return paymentRepository.save(Payment.createCod(orderId, userId, amount));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<PaymentSummary> findSummaryByOrderId(Long orderId) {
        return paymentRepository.findByOrderId(orderId).map(Payment::summary);
    }

    @Override
    @Transactional
    public Payment updateStatusForOrder(Long orderId, PaymentStatus status) {
        Payment payment = paymentRepository.findByOrderId(orderId)
                .orElseThrow(PaymentNotFoundException::new);
        return paymentRepository.save(payment.updateStatus(status));
    }

    @Override
    @Transactional
    public Payment cancelPendingForOrder(Long orderId) {
        Payment payment = paymentRepository.findByOrderId(orderId)
                .orElseThrow(PaymentNotFoundException::new);
        return paymentRepository.save(payment.cancelIfPending());
    }

    @Override
    @Transactional
    public Payment markPaidIfPending(Long orderId) {
        Payment payment = paymentRepository.findByOrderId(orderId)
                .orElseThrow(PaymentNotFoundException::new);
        return paymentRepository.save(payment.markPaidIfPending());
    }
}
