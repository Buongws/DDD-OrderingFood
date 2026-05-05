package com.foodordering.ordering.api.dto;

import java.math.BigDecimal;

public record OrderAddressResponse(
        Long addressId,
        String recipientName,
        String phoneNumber,
        String streetAddress,
        String ward,
        String district,
        String city,
        BigDecimal latitude,
        BigDecimal longitude
) {
}
