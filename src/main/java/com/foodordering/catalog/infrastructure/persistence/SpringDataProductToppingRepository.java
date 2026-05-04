package com.foodordering.catalog.infrastructure.persistence;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataProductToppingRepository extends JpaRepository<ProductToppingEntity, Long> {

    List<ProductToppingEntity> findAllByProductIdOrderByDisplayOrderAscIdAsc(Long productId);

    List<ProductToppingEntity> findAllByProductIdAndAvailableTrueOrderByDisplayOrderAscIdAsc(Long productId);

    Optional<ProductToppingEntity> findByIdAndProductId(Long id, Long productId);
}
