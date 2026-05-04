package com.foodordering.catalog.api.mapper;

import com.foodordering.catalog.api.dto.ProductToppingResponse;
import com.foodordering.catalog.api.dto.ProductVariantResponse;
import com.foodordering.catalog.domain.Product;
import com.foodordering.catalog.domain.ProductTopping;
import com.foodordering.catalog.domain.ProductVariant;
import org.springframework.stereotype.Component;

@Component
public class ProductOptionApiMapper {

    public ProductVariantResponse toResponse(ProductVariant variant) {
        return new ProductVariantResponse(
                variant.id(),
                variant.productId(),
                variant.name(),
                variant.additionalPrice(),
                Product.CURRENCY,
                variant.available(),
                variant.displayOrder()
        );
    }

    public ProductToppingResponse toResponse(ProductTopping topping) {
        return new ProductToppingResponse(
                topping.id(),
                topping.productId(),
                topping.name(),
                topping.additionalPrice(),
                Product.CURRENCY,
                topping.required(),
                topping.available(),
                topping.displayOrder()
        );
    }
}
