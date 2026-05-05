package com.foodordering.analytics.api;

import com.foodordering.analytics.api.dto.BestSellingProductResponse;
import com.foodordering.analytics.api.dto.CustomerStatisticsResponse;
import com.foodordering.analytics.api.dto.OrderStatusReportResponse;
import com.foodordering.analytics.api.dto.RevenueSummaryResponse;
import com.foodordering.analytics.api.mapper.AnalyticsApiMapper;
import com.foodordering.analytics.application.AnalyticsService;
import com.foodordering.shared.api.ApiResponse;
import com.foodordering.shared.api.PageResponse;
import com.foodordering.shared.constants.ApiPaths;
import com.foodordering.shared.util.PageableFactory;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiPaths.ADMIN_ANALYTICS)
@Tag(name = "Admin analytics")
public class AdminAnalyticsController {

    private final AnalyticsService analyticsService;
    private final AnalyticsApiMapper mapper;

    public AdminAnalyticsController(AnalyticsService analyticsService, AnalyticsApiMapper mapper) {
        this.analyticsService = analyticsService;
        this.mapper = mapper;
    }

    @GetMapping("/revenue")
    @Operation(summary = "Get revenue analytics")
    public ApiResponse<RevenueSummaryResponse> revenue() {
        return ApiResponse.success(
                "Revenue summary",
                mapper.toResponse(analyticsService.getRevenueSummary())
        );
    }

    @GetMapping("/orders")
    @Operation(summary = "Get order status analytics")
    public ApiResponse<OrderStatusReportResponse> orders() {
        return ApiResponse.success(
                "Order status report",
                mapper.toResponse(analyticsService.getOrderStatusReport())
        );
    }

    @GetMapping("/best-selling-products")
    @Operation(summary = "List best-selling product snapshots")
    public ApiResponse<PageResponse<BestSellingProductResponse>> bestSellingProducts(
            @RequestParam(defaultValue = "" + PageableFactory.DEFAULT_PAGE) int page,
            @RequestParam(defaultValue = "" + PageableFactory.DEFAULT_SIZE) int size
    ) {
        return ApiResponse.success(
                "Best-selling products",
                PageResponse.from(analyticsService.getBestSellingProducts(page, size).map(mapper::toResponse))
        );
    }

    @GetMapping("/customers")
    @Operation(summary = "Get customer analytics")
    public ApiResponse<CustomerStatisticsResponse> customers() {
        return ApiResponse.success(
                "Customer statistics",
                mapper.toResponse(analyticsService.getCustomerStatistics())
        );
    }
}
