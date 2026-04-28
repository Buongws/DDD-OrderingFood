package com.foodordering.customer.domain;

import java.util.List;
import java.util.Optional;

public interface CustomerAddressRepository {

    List<CustomerAddress> findAllByUserId(Long userId);

    Optional<CustomerAddress> findByIdAndUserId(Long id, Long userId);

    long countByUserId(Long userId);

    void clearDefaultForUser(Long userId);

    CustomerAddress save(CustomerAddress address);

    void delete(CustomerAddress address);
}
