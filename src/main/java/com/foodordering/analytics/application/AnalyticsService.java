package com.foodordering.analytics.application;

import com.foodordering.analytics.application.dto.BestSellingProduct;
import com.foodordering.analytics.application.dto.CustomerStatistics;
import com.foodordering.analytics.application.dto.OrderStatusReport;
import com.foodordering.analytics.application.dto.RevenueSummary;
import org.springframework.data.domain.Page;

public interface AnalyticsService {

    RevenueSummary getRevenueSummary();

    OrderStatusReport getOrderStatusReport();

    Page<BestSellingProduct> getBestSellingProducts(int page, int size);

    CustomerStatistics getCustomerStatistics();
}
