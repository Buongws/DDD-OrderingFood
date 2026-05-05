package com.foodordering.analytics.application.dto;

import java.math.BigDecimal;

public record BestSellingProduct(
        Long productId,
        String productName,
        Long quantitySold,
        BigDecimal salesAmount
) {
}
