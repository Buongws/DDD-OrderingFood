package com.foodordering.customer.api.mapper;

import com.foodordering.customer.api.dto.AddressResponse;
import com.foodordering.customer.domain.CustomerAddress;
import org.springframework.stereotype.Component;

@Component
public class CustomerAddressApiMapper {

    public AddressResponse toResponse(CustomerAddress address) {
        return new AddressResponse(
                address.id(),
                address.recipientName(),
                address.phoneNumber(),
                address.streetAddress(),
                address.ward(),
                address.district(),
                address.city(),
                address.latitude(),
                address.longitude(),
                address.defaultAddress(),
                address.createdAt(),
                address.updatedAt()
        );
    }
}
