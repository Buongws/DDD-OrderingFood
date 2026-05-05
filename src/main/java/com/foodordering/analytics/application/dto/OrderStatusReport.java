package com.foodordering.analytics.application.dto;

import java.util.List;

public record OrderStatusReport(
        long totalOrders,
        long pendingOrders,
        long confirmedOrders,
        long preparingOrders,
        long shippingOrders,
        long completedOrders,
        long cancelledOrders,
        List<OrderStatusCount> statuses
) {
}
