package com.foodordering.ordering.infrastructure.persistence;

import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataOrderRepository extends JpaRepository<OrderEntity, Long> {

    Page<OrderEntity> findAllByUserId(Long userId, Pageable pageable);

    Optional<OrderEntity> findById(Long id);

    Optional<OrderEntity> findByIdAndUserId(Long id, Long userId);
}
