package com.foodordering.catalog.infrastructure.persistence;

import com.foodordering.catalog.domain.ProductVariant;
import org.springframework.stereotype.Component;

@Component
public class ProductVariantPersistenceMapper {

    ProductVariantEntity toEntity(ProductVariant variant) {
        ProductVariantEntity entity = new ProductVariantEntity();
        entity.setId(variant.id());
        entity.setProductId(variant.productId());
        entity.setName(variant.name());
        entity.setAdditionalPrice(variant.additionalPrice());
        entity.setAvailable(variant.available());
        entity.setDisplayOrder(variant.displayOrder());
        return entity;
    }

    ProductVariant toDomain(ProductVariantEntity entity) {
        return new ProductVariant(
                entity.getId(),
                entity.getProductId(),
                entity.getName(),
                entity.getAdditionalPrice(),
                entity.isAvailable(),
                entity.getDisplayOrder()
        );
    }
}
