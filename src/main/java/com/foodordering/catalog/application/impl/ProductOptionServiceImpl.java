package com.foodordering.catalog.application.impl;

import com.foodordering.catalog.application.ProductOptionService;
import com.foodordering.catalog.domain.ProductNotFoundException;
import com.foodordering.catalog.domain.ProductRepository;
import com.foodordering.catalog.domain.ProductTopping;
import com.foodordering.catalog.domain.ProductToppingNotFoundException;
import com.foodordering.catalog.domain.ProductToppingRepository;
import com.foodordering.catalog.domain.ProductVariant;
import com.foodordering.catalog.domain.ProductVariantNotFoundException;
import com.foodordering.catalog.domain.ProductVariantRepository;
import java.math.BigDecimal;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProductOptionServiceImpl implements ProductOptionService {

    private final ProductRepository productRepository;
    private final ProductVariantRepository variantRepository;
    private final ProductToppingRepository toppingRepository;

    public ProductOptionServiceImpl(
            ProductRepository productRepository,
            ProductVariantRepository variantRepository,
            ProductToppingRepository toppingRepository
    ) {
        this.productRepository = productRepository;
        this.variantRepository = variantRepository;
        this.toppingRepository = toppingRepository;
    }

    @Override
    @Transactional
    public ProductVariant createVariant(
            Long productId,
            String name,
            BigDecimal additionalPrice,
            boolean available,
            int displayOrder
    ) {
        requireProduct(productId);
        return variantRepository.save(ProductVariant.create(productId, name, additionalPrice, available, displayOrder));
    }

    @Override
    @Transactional
    public ProductVariant updateVariant(
            Long productId,
            Long variantId,
            String name,
            BigDecimal additionalPrice,
            boolean available,
            int displayOrder
    ) {
        requireProduct(productId);
        ProductVariant variant = variantRepository.findByIdAndProductId(variantId, productId)
                .orElseThrow(ProductVariantNotFoundException::new);
        return variantRepository.save(variant.update(name, additionalPrice, available, displayOrder));
    }

    @Override
    @Transactional
    public void deactivateVariant(Long productId, Long variantId) {
        requireProduct(productId);
        ProductVariant variant = variantRepository.findByIdAndProductId(variantId, productId)
                .orElseThrow(ProductVariantNotFoundException::new);
        variantRepository.save(variant.deactivate());
    }

    @Override
    @Transactional
    public ProductTopping createTopping(
            Long productId,
            String name,
            BigDecimal additionalPrice,
            boolean required,
            boolean available,
            int displayOrder
    ) {
        requireProduct(productId);
        return toppingRepository.save(ProductTopping.create(
                productId,
                name,
                additionalPrice,
                required,
                available,
                displayOrder
        ));
    }

    @Override
    @Transactional
    public ProductTopping updateTopping(
            Long productId,
            Long toppingId,
            String name,
            BigDecimal additionalPrice,
            boolean required,
            boolean available,
            int displayOrder
    ) {
        requireProduct(productId);
        ProductTopping topping = toppingRepository.findByIdAndProductId(toppingId, productId)
                .orElseThrow(ProductToppingNotFoundException::new);
        return toppingRepository.save(topping.update(name, additionalPrice, required, available, displayOrder));
    }

    @Override
    @Transactional
    public void deactivateTopping(Long productId, Long toppingId) {
        requireProduct(productId);
        ProductTopping topping = toppingRepository.findByIdAndProductId(toppingId, productId)
                .orElseThrow(ProductToppingNotFoundException::new);
        toppingRepository.save(topping.deactivate());
    }

    private void requireProduct(Long productId) {
        productRepository.findById(productId)
                .orElseThrow(ProductNotFoundException::new);
    }
}
