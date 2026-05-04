package com.foodordering.catalog.domain;

import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface CategoryRepository {

    Page<Category> findAll(Pageable pageable);

    Page<Category> findAllActive(Pageable pageable);

    Optional<Category> findById(Long id);

    Optional<Category> findActiveById(Long id);

    boolean existsActiveById(Long id);

    Category save(Category category);
}
