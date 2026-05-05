package com.foodordering.analytics.api.dto;

import java.math.BigDecimal;

public record RevenueSummaryResponse(
        BigDecimal paidRevenue,
        long paidPaymentCount,
        long pendingPaymentCount,
        BigDecimal refundedAmount,
        long refundedPaymentCount,
        long orderCount,
        BigDecimal discountTotal
) {
}
