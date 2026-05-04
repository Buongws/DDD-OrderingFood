package com.foodordering.catalog.infrastructure.persistence;

import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataCategoryRepository extends JpaRepository<CategoryEntity, Long> {

    Page<CategoryEntity> findAllByActiveTrue(Pageable pageable);

    Optional<CategoryEntity> findByIdAndActiveTrue(Long id);

    boolean existsByIdAndActiveTrue(Long id);
}
