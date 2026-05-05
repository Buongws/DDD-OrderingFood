package com.foodordering.ordering.infrastructure.persistence;

import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SpringDataOrderRepository extends JpaRepository<OrderEntity, Long> {

    Page<OrderEntity> findAllByUserId(Long userId, Pageable pageable);

    Optional<OrderEntity> findById(Long id);

    Optional<OrderEntity> findByIdAndUserId(Long id, Long userId);

    @Query("""
            select case when count(orderEntity) > 0 then true else false end
            from OrderEntity orderEntity
            join orderEntity.items item
            where orderEntity.userId = :userId
              and orderEntity.status = com.foodordering.ordering.domain.OrderStatus.COMPLETED
              and item.productId = :productId
            """)
    boolean existsCompletedOrderContainingProduct(
            @Param("userId") Long userId,
            @Param("productId") Long productId
    );
}
