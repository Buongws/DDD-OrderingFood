package com.foodordering.catalog.api;

import com.foodordering.catalog.api.dto.CategoryRequest;
import com.foodordering.catalog.api.dto.CategoryResponse;
import com.foodordering.catalog.api.dto.ProductRequest;
import com.foodordering.catalog.api.dto.ProductResponse;
import com.foodordering.catalog.api.mapper.CategoryApiMapper;
import com.foodordering.catalog.api.mapper.ProductApiMapper;
import com.foodordering.catalog.application.CategoryService;
import com.foodordering.catalog.application.ProductService;
import com.foodordering.shared.api.ApiResponse;
import com.foodordering.shared.api.PageResponse;
import com.foodordering.shared.constants.ApiPaths;
import com.foodordering.shared.util.PageableFactory;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiPaths.ADMIN_CATALOG)
@Tag(name = "Admin catalog")
public class AdminCatalogController {

    private final CategoryService categoryService;
    private final ProductService productService;
    private final CategoryApiMapper categoryMapper;
    private final ProductApiMapper productMapper;

    public AdminCatalogController(
            CategoryService categoryService,
            ProductService productService,
            CategoryApiMapper categoryMapper,
            ProductApiMapper productMapper
    ) {
        this.categoryService = categoryService;
        this.productService = productService;
        this.categoryMapper = categoryMapper;
        this.productMapper = productMapper;
    }

    @GetMapping(ApiPaths.CATEGORIES)
    @Operation(summary = "List catalog categories for administration")
    public ApiResponse<PageResponse<CategoryResponse>> listCategories(
            @RequestParam(defaultValue = "" + PageableFactory.DEFAULT_PAGE) int page,
            @RequestParam(defaultValue = "" + PageableFactory.DEFAULT_SIZE) int size
    ) {
        return ApiResponse.success(
                "Admin catalog categories",
                PageResponse.from(categoryService.listAdminCategories(page, size).map(categoryMapper::toResponse))
        );
    }

    @GetMapping(ApiPaths.CATEGORIES + "/{categoryId}")
    @Operation(summary = "Get a catalog category for administration")
    public ApiResponse<CategoryResponse> getCategory(@PathVariable Long categoryId) {
        return ApiResponse.success(
                "Admin catalog category",
                categoryMapper.toResponse(categoryService.getAdminCategory(categoryId))
        );
    }

    @PostMapping(ApiPaths.CATEGORIES)
    @Operation(summary = "Create a catalog category")
    public ResponseEntity<ApiResponse<CategoryResponse>> createCategory(@Valid @RequestBody CategoryRequest request) {
        CategoryResponse response = categoryMapper.toResponse(categoryService.createCategory(
                request.name(),
                request.description(),
                request.displayOrder(),
                request.activeOrDefault()
        ));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Category created", response));
    }

    @PutMapping(ApiPaths.CATEGORIES + "/{categoryId}")
    @Operation(summary = "Update a catalog category")
    public ApiResponse<CategoryResponse> updateCategory(
            @PathVariable Long categoryId,
            @Valid @RequestBody CategoryRequest request
    ) {
        return ApiResponse.success(
                "Category updated",
                categoryMapper.toResponse(categoryService.updateCategory(
                        categoryId,
                        request.name(),
                        request.description(),
                        request.displayOrder(),
                        request.activeOrDefault()
                ))
        );
    }

    @DeleteMapping(ApiPaths.CATEGORIES + "/{categoryId}")
    @Operation(summary = "Deactivate a catalog category")
    public ApiResponse<Void> deleteCategory(@PathVariable Long categoryId) {
        categoryService.deactivateCategory(categoryId);
        return ApiResponse.success("Category deactivated", null);
    }

    @GetMapping(ApiPaths.PRODUCTS)
    @Operation(summary = "List catalog products for administration")
    public ApiResponse<PageResponse<ProductResponse>> listProducts(
            @RequestParam(defaultValue = "" + PageableFactory.DEFAULT_PAGE) int page,
            @RequestParam(defaultValue = "" + PageableFactory.DEFAULT_SIZE) int size
    ) {
        return ApiResponse.success(
                "Admin catalog products",
                PageResponse.from(productService.listAdminProducts(page, size).map(productMapper::toResponse))
        );
    }

    @GetMapping(ApiPaths.PRODUCTS + "/{productId}")
    @Operation(summary = "Get a catalog product for administration")
    public ApiResponse<ProductResponse> getProduct(@PathVariable Long productId) {
        return ApiResponse.success(
                "Admin catalog product",
                productMapper.toResponse(productService.getAdminProduct(productId))
        );
    }

    @PostMapping(ApiPaths.PRODUCTS)
    @Operation(summary = "Create a catalog product")
    public ResponseEntity<ApiResponse<ProductResponse>> createProduct(@Valid @RequestBody ProductRequest request) {
        ProductResponse response = productMapper.toResponse(productService.createProduct(
                request.categoryId(),
                request.name(),
                request.description(),
                request.basePrice(),
                request.imageUrl(),
                request.availableOrDefault()
        ));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Product created", response));
    }

    @PutMapping(ApiPaths.PRODUCTS + "/{productId}")
    @Operation(summary = "Update a catalog product")
    public ApiResponse<ProductResponse> updateProduct(
            @PathVariable Long productId,
            @Valid @RequestBody ProductRequest request
    ) {
        return ApiResponse.success(
                "Product updated",
                productMapper.toResponse(productService.updateProduct(
                        productId,
                        request.categoryId(),
                        request.name(),
                        request.description(),
                        request.basePrice(),
                        request.imageUrl(),
                        request.availableOrDefault()
                ))
        );
    }

    @DeleteMapping(ApiPaths.PRODUCTS + "/{productId}")
    @Operation(summary = "Deactivate a catalog product")
    public ApiResponse<Void> deleteProduct(@PathVariable Long productId) {
        productService.deactivateProduct(productId);
        return ApiResponse.success("Product deactivated", null);
    }
}
