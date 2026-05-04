package com.foodordering.cart.api.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public record AddCartItemRequest(
        @NotNull
        Long productId,

        Long variantId,

        List<@NotNull Long> toppingIds,

        @NotNull
        @Min(1)
        Integer quantity
) {

    public List<Long> toppingIdsOrEmpty() {
        return toppingIds == null ? List.of() : toppingIds;
    }
}
