package com.foodordering.promotion.api;

import com.foodordering.promotion.api.dto.CouponRequest;
import com.foodordering.promotion.api.dto.CouponResponse;
import com.foodordering.promotion.api.mapper.PromotionApiMapper;
import com.foodordering.promotion.application.PromotionService;
import com.foodordering.shared.api.ApiResponse;
import com.foodordering.shared.api.PageResponse;
import com.foodordering.shared.constants.ApiPaths;
import com.foodordering.shared.util.PageableFactory;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiPaths.ADMIN_COUPONS)
@Tag(name = "Admin coupons")
public class AdminCouponController {

    private final PromotionService promotionService;
    private final PromotionApiMapper mapper;

    public AdminCouponController(PromotionService promotionService, PromotionApiMapper mapper) {
        this.promotionService = promotionService;
        this.mapper = mapper;
    }

    @PostMapping
    @Operation(summary = "Create a coupon")
    public ResponseEntity<ApiResponse<CouponResponse>> create(@Valid @RequestBody CouponRequest request) {
        CouponResponse response = mapper.toResponse(promotionService.createCoupon(
                request.code(),
                request.discountType(),
                request.discountValue(),
                request.minimumOrderAmount(),
                request.maximumDiscountAmount(),
                request.totalUsageLimit(),
                request.perUserUsageLimit(),
                request.startsAt(),
                request.endsAt(),
                request.activeOrDefault()
        ));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Coupon created", response));
    }

    @GetMapping
    @Operation(summary = "List coupons for administration")
    public ApiResponse<PageResponse<CouponResponse>> list(
            @RequestParam(defaultValue = "" + PageableFactory.DEFAULT_PAGE) int page,
            @RequestParam(defaultValue = "" + PageableFactory.DEFAULT_SIZE) int size
    ) {
        return ApiResponse.success(
                "Admin coupons",
                PageResponse.from(promotionService.listAdminCoupons(page, size).map(mapper::toResponse))
        );
    }

    @GetMapping("/{couponId}")
    @Operation(summary = "Get a coupon for administration")
    public ApiResponse<CouponResponse> get(@PathVariable Long couponId) {
        return ApiResponse.success(
                "Admin coupon",
                mapper.toResponse(promotionService.getAdminCoupon(couponId))
        );
    }

    @PutMapping("/{couponId}")
    @Operation(summary = "Update a coupon")
    public ApiResponse<CouponResponse> update(
            @PathVariable Long couponId,
            @Valid @RequestBody CouponRequest request
    ) {
        return ApiResponse.success(
                "Coupon updated",
                mapper.toResponse(promotionService.updateCoupon(
                        couponId,
                        request.code(),
                        request.discountType(),
                        request.discountValue(),
                        request.minimumOrderAmount(),
                        request.maximumDiscountAmount(),
                        request.totalUsageLimit(),
                        request.perUserUsageLimit(),
                        request.startsAt(),
                        request.endsAt(),
                        request.activeOrDefault()
                ))
        );
    }

    @DeleteMapping("/{couponId}")
    @Operation(summary = "Deactivate a coupon")
    public ApiResponse<Void> deactivate(@PathVariable Long couponId) {
        promotionService.deactivateCoupon(couponId);
        return ApiResponse.success("Coupon deactivated", null);
    }
}
