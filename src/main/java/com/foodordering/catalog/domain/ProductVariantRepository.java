package com.foodordering.catalog.domain;

import java.util.List;
import java.util.Optional;

public interface ProductVariantRepository {

    List<ProductVariant> findAllByProductId(Long productId);

    List<ProductVariant> findAllAvailableByProductId(Long productId);

    Optional<ProductVariant> findByIdAndProductId(Long id, Long productId);

    ProductVariant save(ProductVariant variant);
}
