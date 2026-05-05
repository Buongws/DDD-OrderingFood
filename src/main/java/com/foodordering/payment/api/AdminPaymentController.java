package com.foodordering.payment.api;

import com.foodordering.ordering.api.dto.OrderDetailResponse;
import com.foodordering.ordering.api.mapper.OrderApiMapper;
import com.foodordering.ordering.application.OrderService;
import com.foodordering.payment.api.dto.PaymentStatusUpdateRequest;
import com.foodordering.shared.api.ApiResponse;
import com.foodordering.shared.constants.ApiPaths;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiPaths.ADMIN_ORDERS)
@Tag(name = "Admin payments")
public class AdminPaymentController {

    private final OrderService orderService;
    private final OrderApiMapper orderMapper;

    public AdminPaymentController(OrderService orderService, OrderApiMapper orderMapper) {
        this.orderService = orderService;
        this.orderMapper = orderMapper;
    }

    @PatchMapping("/{orderId}/payment-status")
    @Operation(summary = "Update an order payment status")
    public ApiResponse<OrderDetailResponse> updatePaymentStatus(
            @PathVariable Long orderId,
            @Valid @RequestBody PaymentStatusUpdateRequest request
    ) {
        return ApiResponse.success(
                "Payment status updated",
                orderMapper.toDetailResponse(orderService.updateAdminPaymentStatus(orderId, request.status()))
        );
    }
}
