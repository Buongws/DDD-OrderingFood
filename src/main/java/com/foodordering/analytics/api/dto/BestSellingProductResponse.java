package com.foodordering.analytics.api.dto;

import java.math.BigDecimal;

public record BestSellingProductResponse(
        Long productId,
        String productName,
        long quantitySold,
        BigDecimal salesAmount
) {
}
