package com.foodordering.catalog.infrastructure.persistence;

import com.foodordering.catalog.domain.Product;
import org.springframework.stereotype.Component;

@Component
public class ProductPersistenceMapper {

    ProductEntity toEntity(Product product) {
        ProductEntity entity = new ProductEntity();
        entity.setId(product.id());
        entity.setCategoryId(product.categoryId());
        entity.setName(product.name());
        entity.setDescription(product.description());
        entity.setBasePrice(product.basePrice());
        entity.setImageUrl(product.imageUrl());
        entity.setAvailable(product.available());
        entity.setAverageRating(product.averageRating());
        entity.setReviewCount(product.reviewCount());
        entity.setRatingTotal(product.ratingTotal());
        entity.setCreatedAt(product.createdAt());
        entity.setUpdatedAt(product.updatedAt());
        return entity;
    }

    Product toDomain(ProductEntity entity) {
        return new Product(
                entity.getId(),
                entity.getCategoryId(),
                entity.getName(),
                entity.getDescription(),
                entity.getBasePrice(),
                entity.getImageUrl(),
                entity.isAvailable(),
                entity.getAverageRating(),
                entity.getReviewCount(),
                entity.getRatingTotal(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }
}
