package com.foodordering.ordering.api.dto;

import java.math.BigDecimal;

public record OrderToppingResponse(
        Long toppingId,
        String toppingName,
        BigDecimal additionalPrice
) {
}
