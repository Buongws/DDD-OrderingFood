package com.foodordering.payment.api.mapper;

import com.foodordering.payment.api.dto.PaymentResponse;
import com.foodordering.payment.domain.PaymentSummary;
import org.springframework.stereotype.Component;

@Component
public class PaymentApiMapper {

    public PaymentResponse toResponse(PaymentSummary payment) {
        if (payment == null) {
            return null;
        }
        return new PaymentResponse(payment.method(), payment.status(), payment.amount());
    }
}
