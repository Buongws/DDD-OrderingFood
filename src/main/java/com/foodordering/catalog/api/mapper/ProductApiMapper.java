package com.foodordering.catalog.api.mapper;

import com.foodordering.catalog.api.dto.ProductDetailResponse;
import com.foodordering.catalog.api.dto.ProductResponse;
import com.foodordering.catalog.domain.Product;
import com.foodordering.catalog.domain.ProductDetails;
import org.springframework.stereotype.Component;

@Component
public class ProductApiMapper {

    private final ProductOptionApiMapper optionMapper;

    public ProductApiMapper(ProductOptionApiMapper optionMapper) {
        this.optionMapper = optionMapper;
    }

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
                product.averageRating(),
                product.reviewCount(),
                product.createdAt(),
                product.updatedAt()
        );
    }

    public ProductDetailResponse toDetailResponse(ProductDetails details) {
        Product product = details.product();
        return new ProductDetailResponse(
                product.id(),
                product.categoryId(),
                product.name(),
                product.description(),
                product.basePrice(),
                Product.CURRENCY,
                product.imageUrl(),
                product.available(),
                product.averageRating(),
                product.reviewCount(),
                product.createdAt(),
                product.updatedAt(),
                details.variants().stream().map(optionMapper::toResponse).toList(),
                details.toppings().stream().map(optionMapper::toResponse).toList()
        );
    }
}
