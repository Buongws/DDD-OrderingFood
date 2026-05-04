package com.foodordering.catalog.domain;

import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ProductRepository {

    Page<Product> findAll(Pageable pageable);

    Page<Product> findAllPublic(Pageable pageable);

    Page<Product> searchPublic(Long categoryId, String keyword, Pageable pageable);

    Optional<Product> findById(Long id);

    Optional<Product> findPublicById(Long id);

    Product save(Product product);
}
