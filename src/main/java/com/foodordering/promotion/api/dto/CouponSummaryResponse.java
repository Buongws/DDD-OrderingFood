package com.foodordering.promotion.api.dto;

import com.foodordering.promotion.domain.DiscountType;
import java.math.BigDecimal;

public record CouponSummaryResponse(
        Long id,
        String code,
        DiscountType discountType,
        BigDecimal discountValue
) {
}
