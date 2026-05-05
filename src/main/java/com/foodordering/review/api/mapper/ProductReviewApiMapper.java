package com.foodordering.review.api.mapper;

import com.foodordering.review.api.dto.ProductReviewResponse;
import com.foodordering.review.domain.ProductReview;
import org.springframework.stereotype.Component;

@Component
public class ProductReviewApiMapper {

    public ProductReviewResponse toResponse(ProductReview review) {
        return new ProductReviewResponse(
                review.id(),
                review.productId(),
                review.userId(),
                review.reviewerName(),
                review.rating(),
                review.comment(),
                review.createdAt(),
                review.updatedAt()
        );
    }
}
