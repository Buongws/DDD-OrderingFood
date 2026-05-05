package com.foodordering.customer.application;

import com.foodordering.customer.domain.CustomerAddress;
import java.math.BigDecimal;
import java.util.List;

public interface CustomerAddressService {

    List<CustomerAddress> listAddresses(String email);

    CustomerAddress createAddress(
            String email,
            String recipientName,
            String phoneNumber,
            String streetAddress,
            String ward,
            String district,
            String city,
            BigDecimal latitude,
            BigDecimal longitude
    );

    CustomerAddress updateAddress(
            String email,
            Long addressId,
            String recipientName,
            String phoneNumber,
            String streetAddress,
            String ward,
            String district,
            String city,
            BigDecimal latitude,
            BigDecimal longitude
    );

    void deleteAddress(String email, Long addressId);

    CustomerAddress setDefaultAddress(String email, Long addressId);
}
