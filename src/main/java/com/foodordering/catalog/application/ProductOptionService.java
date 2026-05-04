package com.foodordering.catalog.application;

import com.foodordering.catalog.domain.ProductTopping;
import com.foodordering.catalog.domain.ProductVariant;
import java.math.BigDecimal;

public interface ProductOptionService {

    ProductVariant createVariant(
            Long productId,
            String name,
            BigDecimal additionalPrice,
            boolean available,
            int displayOrder
    );

    ProductVariant updateVariant(
            Long productId,
            Long variantId,
            String name,
            BigDecimal additionalPrice,
            boolean available,
            int displayOrder
    );

    void deactivateVariant(Long productId, Long variantId);

    ProductTopping createTopping(
            Long productId,
            String name,
            BigDecimal additionalPrice,
            boolean required,
            boolean available,
            int displayOrder
    );

    ProductTopping updateTopping(
            Long productId,
            Long toppingId,
            String name,
            BigDecimal additionalPrice,
            boolean required,
            boolean available,
            int displayOrder
    );

    void deactivateTopping(Long productId, Long toppingId);
}
