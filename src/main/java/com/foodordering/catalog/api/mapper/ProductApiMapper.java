package com.foodordering.catalog.api.mapper;

import com.foodordering.catalog.api.dto.ProductResponse;
import com.foodordering.catalog.domain.Product;
import org.springframework.stereotype.Component;

@Component
public class ProductApiMapper {

    public ProductResponse toResponse(Product product) {
        return new ProductResponse(
                product.id(),
                product.categoryId(),
                product.name(),
                product.description(),
                product.basePrice(),
                Product.CURRENCY,
                product.imageUrl(),
                product.available(),
                product.createdAt(),
                product.updatedAt()
        );
    }
}
