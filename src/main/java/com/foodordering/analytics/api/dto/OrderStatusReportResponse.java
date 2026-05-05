package com.foodordering.analytics.api.dto;

import java.util.List;

public record OrderStatusReportResponse(
        long totalOrders,
        long pendingOrders,
        long confirmedOrders,
        long preparingOrders,
        long shippingOrders,
        long completedOrders,
        long cancelledOrders,
        List<OrderStatusCountResponse> statuses
) {
}
