package com.foodordering.review.domain;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ProductReviewRepository {

    boolean existsByProductIdAndUserId(Long productId, Long userId);

    Page<ProductReview> findAllByProductId(Long productId, Pageable pageable);

    ProductReview save(ProductReview review);
}
