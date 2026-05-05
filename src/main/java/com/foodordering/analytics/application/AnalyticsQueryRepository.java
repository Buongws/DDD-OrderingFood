package com.foodordering.analytics.application;

import com.foodordering.analytics.application.dto.BestSellingProduct;
import com.foodordering.analytics.application.dto.CustomerStatistics;
import com.foodordering.analytics.application.dto.OrderStatusReport;
import com.foodordering.analytics.application.dto.RevenueSummary;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface AnalyticsQueryRepository {

    RevenueSummary revenueSummary();

    OrderStatusReport orderStatusReport();

    Page<BestSellingProduct> bestSellingProducts(Pageable pageable);

    CustomerStatistics customerStatistics(int recentDays);
}
