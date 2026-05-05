package com.foodordering.analytics.application.dto;

import java.math.BigDecimal;

public record RevenueSummary(
        BigDecimal paidRevenue,
        long paidPaymentCount,
        long pendingPaymentCount,
        BigDecimal refundedAmount,
        long refundedPaymentCount,
        long orderCount,
        BigDecimal discountTotal
) {
}
