package com.foodordering.analytics.api.dto;

public record CustomerStatisticsResponse(
        long totalCustomers,
        long recentCustomers,
        int recentDays
) {
}
