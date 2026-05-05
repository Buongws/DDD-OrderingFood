package com.foodordering.analytics.api.mapper;

import com.foodordering.analytics.api.dto.BestSellingProductResponse;
import com.foodordering.analytics.api.dto.CustomerStatisticsResponse;
import com.foodordering.analytics.api.dto.OrderStatusCountResponse;
import com.foodordering.analytics.api.dto.OrderStatusReportResponse;
import com.foodordering.analytics.api.dto.RevenueSummaryResponse;
import com.foodordering.analytics.application.dto.BestSellingProduct;
import com.foodordering.analytics.application.dto.CustomerStatistics;
import com.foodordering.analytics.application.dto.OrderStatusCount;
import com.foodordering.analytics.application.dto.OrderStatusReport;
import com.foodordering.analytics.application.dto.RevenueSummary;
import org.springframework.stereotype.Component;

@Component
public class AnalyticsApiMapper {

    public RevenueSummaryResponse toResponse(RevenueSummary summary) {
        return new RevenueSummaryResponse(
                summary.paidRevenue(),
                summary.paidPaymentCount(),
                summary.pendingPaymentCount(),
                summary.refundedAmount(),
                summary.refundedPaymentCount(),
                summary.orderCount(),
                summary.discountTotal()
        );
    }

    public OrderStatusReportResponse toResponse(OrderStatusReport report) {
        return new OrderStatusReportResponse(
                report.totalOrders(),
                report.pendingOrders(),
                report.confirmedOrders(),
                report.preparingOrders(),
                report.shippingOrders(),
                report.completedOrders(),
                report.cancelledOrders(),
                report.statuses().stream().map(this::toResponse).toList()
        );
    }

    public BestSellingProductResponse toResponse(BestSellingProduct product) {
        return new BestSellingProductResponse(
                product.productId(),
                product.productName(),
                product.quantitySold(),
                product.salesAmount()
        );
    }

    public CustomerStatisticsResponse toResponse(CustomerStatistics statistics) {
        return new CustomerStatisticsResponse(
                statistics.totalCustomers(),
                statistics.recentCustomers(),
                statistics.recentDays()
        );
    }

    private OrderStatusCountResponse toResponse(OrderStatusCount count) {
        return new OrderStatusCountResponse(count.status(), count.count());
    }
}
