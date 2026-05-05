package com.foodordering.ordering.domain;

import java.math.BigDecimal;

public record OrderToppingSnapshot(
        Long toppingId,
        String toppingName,
        BigDecimal additionalPrice
) {
}
