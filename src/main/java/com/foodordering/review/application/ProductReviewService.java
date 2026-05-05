package com.foodordering.review.application;

import com.foodordering.review.domain.ProductReview;
import org.springframework.data.domain.Page;

public interface ProductReviewService {

    ProductReview createReview(String email, Long productId, int rating, String comment);

    Page<ProductReview> listProductReviews(Long productId, int page, int size);
}
