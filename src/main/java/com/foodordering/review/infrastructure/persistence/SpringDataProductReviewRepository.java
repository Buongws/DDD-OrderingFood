package com.foodordering.review.infrastructure.persistence;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataProductReviewRepository extends JpaRepository<ProductReviewEntity, Long> {

    boolean existsByProductIdAndUserId(Long productId, Long userId);

    Page<ProductReviewEntity> findAllByProductId(Long productId, Pageable pageable);
}
