package com.foodordering.review.infrastructure.persistence;

import com.foodordering.review.domain.ProductReview;
import org.springframework.stereotype.Component;

@Component
public class ProductReviewPersistenceMapper {

    ProductReviewEntity toEntity(ProductReview review) {
        ProductReviewEntity entity = new ProductReviewEntity();
        entity.setId(review.id());
        entity.setProductId(review.productId());
        entity.setUserId(review.userId());
        entity.setReviewerName(review.reviewerName());
        entity.setRating(review.rating());
        entity.setComment(review.comment());
        entity.setCreatedAt(review.createdAt());
        entity.setUpdatedAt(review.updatedAt());
        return entity;
    }

    ProductReview toDomain(ProductReviewEntity entity) {
        return new ProductReview(
                entity.getId(),
                entity.getProductId(),
                entity.getUserId(),
                entity.getReviewerName(),
                entity.getRating(),
                entity.getComment(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }
}
