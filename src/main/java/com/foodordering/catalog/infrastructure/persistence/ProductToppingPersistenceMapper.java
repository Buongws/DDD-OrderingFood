package com.foodordering.catalog.infrastructure.persistence;

import com.foodordering.catalog.domain.ProductTopping;
import org.springframework.stereotype.Component;

@Component
public class ProductToppingPersistenceMapper {

    ProductToppingEntity toEntity(ProductTopping topping) {
        ProductToppingEntity entity = new ProductToppingEntity();
        entity.setId(topping.id());
        entity.setProductId(topping.productId());
        entity.setName(topping.name());
        entity.setAdditionalPrice(topping.additionalPrice());
        entity.setRequired(topping.required());
        entity.setAvailable(topping.available());
        entity.setDisplayOrder(topping.displayOrder());
        return entity;
    }

    ProductTopping toDomain(ProductToppingEntity entity) {
        return new ProductTopping(
                entity.getId(),
                entity.getProductId(),
                entity.getName(),
                entity.getAdditionalPrice(),
                entity.isRequired(),
                entity.isAvailable(),
                entity.getDisplayOrder()
        );
    }
}
