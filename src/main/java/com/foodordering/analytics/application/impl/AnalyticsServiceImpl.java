package com.foodordering.analytics.application.impl;

import com.foodordering.analytics.application.AnalyticsQueryRepository;
import com.foodordering.analytics.application.AnalyticsService;
import com.foodordering.analytics.application.dto.BestSellingProduct;
import com.foodordering.analytics.application.dto.CustomerStatistics;
import com.foodordering.analytics.application.dto.OrderStatusReport;
import com.foodordering.analytics.application.dto.RevenueSummary;
import com.foodordering.shared.util.PageableFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AnalyticsServiceImpl implements AnalyticsService {

    private static final int RECENT_CUSTOMER_DAYS = 30;
    private static final Sort BEST_SELLING_SORT = Sort.by(
            Sort.Order.desc("quantitySold"),
            Sort.Order.desc("salesAmount"),
            Sort.Order.asc("productId")
    );

    private final AnalyticsQueryRepository queryRepository;

    public AnalyticsServiceImpl(AnalyticsQueryRepository queryRepository) {
        this.queryRepository = queryRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public RevenueSummary getRevenueSummary() {
        return queryRepository.revenueSummary();
    }

    @Override
    @Transactional(readOnly = true)
    public OrderStatusReport getOrderStatusReport() {
        return queryRepository.orderStatusReport();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<BestSellingProduct> getBestSellingProducts(int page, int size) {
        return queryRepository.bestSellingProducts(PageableFactory.create(page, size, BEST_SELLING_SORT));
    }

    @Override
    @Transactional(readOnly = true)
    public CustomerStatistics getCustomerStatistics() {
        return queryRepository.customerStatistics(RECENT_CUSTOMER_DAYS);
    }
}
