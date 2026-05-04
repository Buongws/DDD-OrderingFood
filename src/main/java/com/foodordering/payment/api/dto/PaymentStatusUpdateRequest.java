package com.foodordering.payment.api.dto;

import com.foodordering.payment.domain.PaymentStatus;
import jakarta.validation.constraints.NotNull;

public record PaymentStatusUpdateRequest(
        @NotNull
        PaymentStatus status
) {
}
