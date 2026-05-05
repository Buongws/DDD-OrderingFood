package com.foodordering.catalog.application;

import com.foodordering.catalog.domain.Product;
import com.foodordering.catalog.domain.ProductDetails;
import java.math.BigDecimal;
import org.springframework.data.domain.Page;

public interface ProductService {

    Page<Product> listPublicProducts(int page, int size);

    Page<Product> searchPublicProducts(Long categoryId, String keyword, int page, int size);

    Product getPublicProduct(Long productId);

    ProductDetails getPublicProductDetails(Long productId);

    Page<Product> listAdminProducts(int page, int size);

    Product getAdminProduct(Long productId);

    Product createProduct(
            Long categoryId,
            String name,
            String description,
            BigDecimal basePrice,
            String imageUrl,
            boolean available
    );

    Product updateProduct(
            Long productId,
            Long categoryId,
            String name,
            String description,
            BigDecimal basePrice,
            String imageUrl,
            boolean available
    );

    void deactivateProduct(Long productId);
}
