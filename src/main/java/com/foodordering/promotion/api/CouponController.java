package com.foodordering.promotion.api;

import com.foodordering.promotion.api.dto.CouponUsageResponse;
import com.foodordering.promotion.api.dto.CouponValidationRequest;
import com.foodordering.promotion.api.dto.CouponValidationResponse;
import com.foodordering.promotion.api.mapper.PromotionApiMapper;
import com.foodordering.promotion.application.PromotionService;
import com.foodordering.shared.api.ApiResponse;
import com.foodordering.shared.api.PageResponse;
import com.foodordering.shared.constants.ApiPaths;
import com.foodordering.shared.util.PageableFactory;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.security.Principal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiPaths.COUPONS)
@Tag(name = "Coupons")
public class CouponController {

    private final PromotionService promotionService;
    private final PromotionApiMapper mapper;

    public CouponController(PromotionService promotionService, PromotionApiMapper mapper) {
        this.promotionService = promotionService;
        this.mapper = mapper;
    }

    @PostMapping("/validate")
    @Operation(summary = "Validate a coupon against the current cart")
    public ApiResponse<CouponValidationResponse> validate(
            Principal principal,
            @Valid @RequestBody CouponValidationRequest request
    ) {
        return ApiResponse.success(
                "Coupon validated",
                mapper.toValidationResponse(promotionService.validateCurrentCart(principal.getName(), request.code()))
        );
    }

    @GetMapping(ApiPaths.ME + "/usages")
    @Operation(summary = "List the current customer's coupon usage history")
    public ApiResponse<PageResponse<CouponUsageResponse>> listUsages(
            Principal principal,
            @RequestParam(defaultValue = "" + PageableFactory.DEFAULT_PAGE) int page,
            @RequestParam(defaultValue = "" + PageableFactory.DEFAULT_SIZE) int size
    ) {
        return ApiResponse.success(
                "Coupon usages",
                PageResponse.from(promotionService.listCurrentUserUsages(principal.getName(), page, size)
                        .map(mapper::toUsageResponse))
        );
    }
}
