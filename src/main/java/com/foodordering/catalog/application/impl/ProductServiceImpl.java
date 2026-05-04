package com.foodordering.catalog.application.impl;

import com.foodordering.catalog.application.ProductService;
import com.foodordering.catalog.domain.CategoryNotFoundException;
import com.foodordering.catalog.domain.CategoryRepository;
import com.foodordering.catalog.domain.InvalidCatalogOperationException;
import com.foodordering.catalog.domain.Product;
import com.foodordering.catalog.domain.ProductDetails;
import com.foodordering.catalog.domain.ProductNotFoundException;
import com.foodordering.catalog.domain.ProductRepository;
import com.foodordering.catalog.domain.ProductToppingRepository;
import com.foodordering.catalog.domain.ProductVariantRepository;
import com.foodordering.shared.util.PageableFactory;
import java.math.BigDecimal;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProductServiceImpl implements ProductService {

    private static final Sort PRODUCT_SORT = Sort.by(
            Sort.Order.desc("createdAt"),
            Sort.Order.asc("id")
    );

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final ProductVariantRepository variantRepository;
    private final ProductToppingRepository toppingRepository;

    public ProductServiceImpl(
            ProductRepository productRepository,
            CategoryRepository categoryRepository,
            ProductVariantRepository variantRepository,
            ProductToppingRepository toppingRepository
    ) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.variantRepository = variantRepository;
        this.toppingRepository = toppingRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Product> listPublicProducts(int page, int size) {
        return productRepository.findAllPublic(PageableFactory.create(page, size, PRODUCT_SORT));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Product> searchPublicProducts(Long categoryId, String keyword, int page, int size) {
        return productRepository.searchPublic(categoryId, normalizeKeyword(keyword), PageableFactory.create(page, size, PRODUCT_SORT));
    }

    @Override
    @Transactional(readOnly = true)
    public Product getPublicProduct(Long productId) {
        return productRepository.findPublicById(productId)
                .orElseThrow(ProductNotFoundException::new);
    }

    @Override
    @Transactional(readOnly = true)
    public ProductDetails getPublicProductDetails(Long productId) {
        Product product = getPublicProduct(productId);
        return new ProductDetails(
                product,
                variantRepository.findAllAvailableByProductId(product.id()),
                toppingRepository.findAllAvailableByProductId(product.id())
        );
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Product> listAdminProducts(int page, int size) {
        return productRepository.findAll(PageableFactory.create(page, size, PRODUCT_SORT));
    }

    @Override
    @Transactional(readOnly = true)
    public Product getAdminProduct(Long productId) {
        return productRepository.findById(productId)
                .orElseThrow(ProductNotFoundException::new);
    }

    @Override
    @Transactional
    public Product createProduct(
            Long categoryId,
            String name,
            String description,
            BigDecimal basePrice,
            String imageUrl,
            boolean available
    ) {
        requireActiveCategory(categoryId);
        return productRepository.save(Product.create(categoryId, name, description, basePrice, imageUrl, available));
    }

    @Override
    @Transactional
    public Product updateProduct(
            Long productId,
            Long categoryId,
            String name,
            String description,
            BigDecimal basePrice,
            String imageUrl,
            boolean available
    ) {
        Product product = productRepository.findById(productId)
                .orElseThrow(ProductNotFoundException::new);
        requireActiveCategory(categoryId);
        return productRepository.save(product.update(categoryId, name, description, basePrice, imageUrl, available));
    }

    @Override
    @Transactional
    public void deactivateProduct(Long productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(ProductNotFoundException::new);
        productRepository.save(product.deactivate());
    }

    private void requireActiveCategory(Long categoryId) {
        if (!categoryRepository.findById(categoryId).isPresent()) {
            throw new CategoryNotFoundException();
        }
        if (!categoryRepository.existsActiveById(categoryId)) {
            throw new InvalidCatalogOperationException("Product category must be active");
        }
    }

    private String normalizeKeyword(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return null;
        }
        return keyword.trim().toLowerCase();
    }
}
