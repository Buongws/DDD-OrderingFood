package com.foodordering.ordering.domain;

import java.math.BigDecimal;

public record OrderAddressSnapshot(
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
