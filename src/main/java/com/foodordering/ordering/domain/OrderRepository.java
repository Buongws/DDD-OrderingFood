package com.foodordering.ordering.domain;

import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface OrderRepository {

    Page<Order> findAll(Pageable pageable);

    Page<Order> findAllByUserId(Long userId, Pageable pageable);

    Optional<Order> findById(Long id);

    Optional<Order> findByIdAndUserId(Long id, Long userId);

    boolean existsCompletedOrderContainingProduct(Long userId, Long productId);

    Order save(Order order);
}
