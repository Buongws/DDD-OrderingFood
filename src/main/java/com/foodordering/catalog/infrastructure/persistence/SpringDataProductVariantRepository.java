package com.foodordering.catalog.infrastructure.persistence;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataProductVariantRepository extends JpaRepository<ProductVariantEntity, Long> {

    List<ProductVariantEntity> findAllByProductIdOrderByDisplayOrderAscIdAsc(Long productId);

    List<ProductVariantEntity> findAllByProductIdAndAvailableTrueOrderByDisplayOrderAscIdAsc(Long productId);

    Optional<ProductVariantEntity> findByIdAndProductId(Long id, Long productId);
}
