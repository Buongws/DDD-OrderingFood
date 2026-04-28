package com.foodordering.customer.infrastructure.persistence;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SpringDataCustomerAddressRepository extends JpaRepository<CustomerAddressEntity, Long> {

    List<CustomerAddressEntity> findAllByUserIdOrderByDefaultAddressDescCreatedAtAsc(Long userId);

    Optional<CustomerAddressEntity> findByIdAndUserId(Long id, Long userId);

    long countByUserId(Long userId);

    @Modifying
    @Query("""
            update CustomerAddressEntity address
            set address.defaultAddress = false, address.updatedAt = :updatedAt
            where address.userId = :userId and address.defaultAddress = true
            """)
    void clearDefaultForUser(@Param("userId") Long userId, @Param("updatedAt") Instant updatedAt);
}
