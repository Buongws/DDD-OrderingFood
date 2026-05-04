package com.foodordering.ordering.api;

import com.foodordering.ordering.api.dto.CreateOrderRequest;
import com.foodordering.ordering.api.dto.OrderDetailResponse;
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
import java.security.Principal;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiPaths.ORDERS)
@Tag(name = "Orders")
public class OrderController {

    private final OrderService orderService;
    private final OrderApiMapper mapper;

    public OrderController(OrderService orderService, OrderApiMapper mapper) {
        this.orderService = orderService;
        this.mapper = mapper;
    }

    @PostMapping
    @Operation(summary = "Create an order from the current customer's cart")
    public ResponseEntity<ApiResponse<OrderDetailResponse>> create(
            Principal principal,
            @Valid @RequestBody CreateOrderRequest request
    ) {
        OrderDetailResponse response = mapper.toDetailResponse(orderService.createOrder(
                principal.getName(),
                request.addressId(),
                request.customerNote(),
                request.couponCode()
        ));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Order created", response));
    }

    @GetMapping
    @Operation(summary = "List the current customer's order history")
    public ApiResponse<PageResponse<OrderSummaryResponse>> list(
            Principal principal,
            @RequestParam(defaultValue = "" + PageableFactory.DEFAULT_PAGE) int page,
            @RequestParam(defaultValue = "" + PageableFactory.DEFAULT_SIZE) int size
    ) {
        return ApiResponse.success(
                "Customer orders",
                PageResponse.from(orderService.listCustomerOrders(principal.getName(), page, size)
                        .map(mapper::toSummaryResponse))
        );
    }

    @GetMapping("/{orderId}")
    @Operation(summary = "Get one of the current customer's orders")
    public ApiResponse<OrderDetailResponse> get(Principal principal, @PathVariable Long orderId) {
        return ApiResponse.success(
                "Customer order",
                mapper.toDetailResponse(orderService.getCustomerOrder(principal.getName(), orderId))
        );
    }

    @PatchMapping("/{orderId}/cancel")
    @Operation(summary = "Cancel one of the current customer's pending orders")
    public ApiResponse<OrderDetailResponse> cancel(Principal principal, @PathVariable Long orderId) {
        return ApiResponse.success(
                "Order cancelled",
                mapper.toDetailResponse(orderService.cancelCustomerOrder(principal.getName(), orderId))
        );
    }
}
