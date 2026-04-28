package com.foodordering.customer.infrastructure.persistence;

import com.foodordering.customer.domain.CustomerAddress;
import org.springframework.stereotype.Component;

@Component
public class CustomerAddressPersistenceMapper {

    CustomerAddressEntity toEntity(CustomerAddress address) {
        CustomerAddressEntity entity = new CustomerAddressEntity();
        entity.setId(address.id());
        entity.setUserId(address.userId());
        entity.setRecipientName(address.recipientName());
        entity.setPhoneNumber(address.phoneNumber());
        entity.setStreetAddress(address.streetAddress());
        entity.setWard(address.ward());
        entity.setDistrict(address.district());
        entity.setCity(address.city());
        entity.setLatitude(address.latitude());
        entity.setLongitude(address.longitude());
        entity.setDefaultAddress(address.defaultAddress());
        entity.setCreatedAt(address.createdAt());
        entity.setUpdatedAt(address.updatedAt());
        return entity;
    }

    CustomerAddress toDomain(CustomerAddressEntity entity) {
        return new CustomerAddress(
                entity.getId(),
                entity.getUserId(),
                entity.getRecipientName(),
                entity.getPhoneNumber(),
                entity.getStreetAddress(),
                entity.getWard(),
                entity.getDistrict(),
                entity.getCity(),
                entity.getLatitude(),
                entity.getLongitude(),
                entity.isDefaultAddress(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }
}
