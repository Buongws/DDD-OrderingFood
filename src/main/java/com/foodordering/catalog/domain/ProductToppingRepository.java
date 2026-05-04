package com.foodordering.catalog.domain;

import java.util.List;
import java.util.Optional;

public interface ProductToppingRepository {

    List<ProductTopping> findAllByProductId(Long productId);

    List<ProductTopping> findAllAvailableByProductId(Long productId);

    Optional<ProductTopping> findByIdAndProductId(Long id, Long productId);

    ProductTopping save(ProductTopping topping);
}
