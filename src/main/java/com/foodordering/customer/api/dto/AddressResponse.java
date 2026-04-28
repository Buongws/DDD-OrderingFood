package com.foodordering.customer.api.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record AddressResponse(
        Long id,
        String recipientName,
        String phoneNumber,
        String streetAddress,
        String ward,
        String district,
        String city,
        BigDecimal latitude,
        BigDecimal longitude,
        boolean defaultAddress,
        Instant createdAt,
        Instant updatedAt
) {
}
