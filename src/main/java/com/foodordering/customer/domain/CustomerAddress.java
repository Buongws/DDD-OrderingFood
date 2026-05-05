package com.foodordering.customer.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;

public class CustomerAddress {

    private final Long id;
    private final Long userId;
    private final String recipientName;
    private final String phoneNumber;
    private final String streetAddress;
    private final String ward;
    private final String district;
    private final String city;
    private final BigDecimal latitude;
    private final BigDecimal longitude;
    private final boolean defaultAddress;
    private final Instant createdAt;
    private final Instant updatedAt;

    public CustomerAddress(
            Long id,
            Long userId,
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
        this.id = id;
        this.userId = Objects.requireNonNull(userId, "userId must not be null");
        this.recipientName = requireText(recipientName, "recipientName");
        this.phoneNumber = requireText(phoneNumber, "phoneNumber");
        this.streetAddress = requireText(streetAddress, "streetAddress");
        this.ward = requireText(ward, "ward");
        this.district = requireText(district, "district");
        this.city = requireText(city, "city");
        this.latitude = latitude;
        this.longitude = longitude;
        this.defaultAddress = defaultAddress;
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt must not be null");
        this.updatedAt = Objects.requireNonNull(updatedAt, "updatedAt must not be null");
    }

    public static CustomerAddress create(
            Long userId,
            String recipientName,
            String phoneNumber,
            String streetAddress,
            String ward,
            String district,
            String city,
            BigDecimal latitude,
            BigDecimal longitude,
            boolean defaultAddress
    ) {
        Instant now = Instant.now();
        return new CustomerAddress(
                null,
                userId,
                recipientName,
                phoneNumber,
                streetAddress,
                ward,
                district,
                city,
                latitude,
                longitude,
                defaultAddress,
                now,
                now
        );
    }

    public CustomerAddress update(
            String recipientName,
            String phoneNumber,
            String streetAddress,
            String ward,
            String district,
            String city,
            BigDecimal latitude,
            BigDecimal longitude
    ) {
        return new CustomerAddress(
                id,
                userId,
                recipientName,
                phoneNumber,
                streetAddress,
                ward,
                district,
                city,
                latitude,
                longitude,
                defaultAddress,
                createdAt,
                Instant.now()
        );
    }

    public CustomerAddress markDefault() {
        return withDefaultAddress(true);
    }

    public CustomerAddress clearDefault() {
        return withDefaultAddress(false);
    }

    private CustomerAddress withDefaultAddress(boolean defaultAddress) {
        return new CustomerAddress(
                id,
                userId,
                recipientName,
                phoneNumber,
                streetAddress,
                ward,
                district,
                city,
                latitude,
                longitude,
                defaultAddress,
                createdAt,
                Instant.now()
        );
    }

    private static String requireText(String value, String fieldName) {
        String trimmed = Objects.requireNonNull(value, fieldName + " must not be null").trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException(fieldName + " must not be blank");
        }
        return trimmed;
    }

    public Long id() {
        return id;
    }

    public Long userId() {
        return userId;
    }

    public String recipientName() {
        return recipientName;
    }

    public String phoneNumber() {
        return phoneNumber;
    }

    public String streetAddress() {
        return streetAddress;
    }

    public String ward() {
        return ward;
    }

    public String district() {
        return district;
    }

    public String city() {
        return city;
    }

    public BigDecimal latitude() {
        return latitude;
    }

    public BigDecimal longitude() {
        return longitude;
    }

    public boolean defaultAddress() {
        return defaultAddress;
    }

    public Instant createdAt() {
        return createdAt;
    }

    public Instant updatedAt() {
        return updatedAt;
    }
}
