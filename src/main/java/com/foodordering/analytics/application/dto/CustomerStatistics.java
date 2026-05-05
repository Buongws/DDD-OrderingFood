package com.foodordering.analytics.application.dto;

public record CustomerStatistics(
        long totalCustomers,
        long recentCustomers,
        int recentDays
) {
}
