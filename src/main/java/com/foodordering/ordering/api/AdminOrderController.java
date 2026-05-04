package com.foodordering.ordering.api;

import com.foodordering.ordering.api.dto.OrderDetailResponse;
import com.foodordering.ordering.api.dto.OrderStatusUpdateRequest;
import com.foodordering.ordering.api.dto.OrderSummaryResponse;
import com.foodordering.ordering.api.mapper.OrderApiMapper;
import com.foodordering.ordering.application.OrderService;
import com.foodordering.shared.api.ApiResponse;
import com.foodordering.shared.api.PageResponse;
import com.foodordering.shared.constants.ApiPaths;
import com.foodordering.shared.util.PageableFactory;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiPaths.ADMIN_ORDERS)
@Tag(name = "Admin orders")
public class AdminOrderController {

    private final OrderService orderService;
    private final OrderApiMapper mapper;

    public AdminOrderController(OrderService orderService, OrderApiMapper mapper) {
        this.orderService = orderService;
        this.mapper = mapper;
    }

    @GetMapping
    @Operation(summary = "List orders for administration")
    public ApiResponse<PageResponse<OrderSummaryResponse>> list(
            @RequestParam(defaultValue = "" + PageableFactory.DEFAULT_PAGE) int page,
            @RequestParam(defaultValue = "" + PageableFactory.DEFAULT_SIZE) int size
    ) {
        return ApiResponse.success(
                "Admin orders",
                PageResponse.from(orderService.listAdminOrders(page, size).map(mapper::toSummaryResponse))
        );
    }

    @GetMapping("/{orderId}")
    @Operation(summary = "Get an order for administration")
    public ApiResponse<OrderDetailResponse> get(@PathVariable Long orderId) {
        return ApiResponse.success(
                "Admin order",
                mapper.toDetailResponse(orderService.getAdminOrder(orderId))
        );
    }

    @PatchMapping("/{orderId}/status")
    @Operation(summary = "Update an order status")
    public ApiResponse<OrderDetailResponse> updateStatus(
            @PathVariable Long orderId,
            @Valid @RequestBody OrderStatusUpdateRequest request
    ) {
        return ApiResponse.success(
                "Order status updated",
                mapper.toDetailResponse(orderService.updateAdminStatus(orderId, request.status()))
        );
    }
}
