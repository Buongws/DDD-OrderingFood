package com.foodordering.catalog.infrastructure.persistence;

import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SpringDataProductRepository extends JpaRepository<ProductEntity, Long> {

    @Query("""
            select product
            from ProductEntity product
            where product.available = true
              and exists (
                select category.id
                from CategoryEntity category
                where category.id = product.categoryId
                  and category.active = true
              )
            """)
    Page<ProductEntity> findAllPublic(Pageable pageable);

    @Query("""
            select product
            from ProductEntity product
            where product.id = :id
              and product.available = true
              and exists (
                select category.id
                from CategoryEntity category
                where category.id = product.categoryId
                  and category.active = true
              )
            """)
    Optional<ProductEntity> findPublicById(@Param("id") Long id);
}
