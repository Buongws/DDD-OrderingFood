package com.foodordering.catalog.api;

import com.foodordering.catalog.api.dto.CategoryRequest;
import com.foodordering.catalog.api.dto.CategoryResponse;
import com.foodordering.catalog.api.dto.ProductToppingRequest;
import com.foodordering.catalog.api.dto.ProductToppingResponse;
import com.foodordering.catalog.api.dto.ProductRequest;
import com.foodordering.catalog.api.dto.ProductResponse;
import com.foodordering.catalog.api.dto.ProductVariantRequest;
import com.foodordering.catalog.api.dto.ProductVariantResponse;
import com.foodordering.catalog.api.mapper.CategoryApiMapper;
import com.foodordering.catalog.api.mapper.ProductApiMapper;
import com.foodordering.catalog.api.mapper.ProductOptionApiMapper;
import com.foodordering.catalog.application.CategoryService;
import com.foodordering.catalog.application.ProductOptionService;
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
    private final ProductOptionService productOptionService;
    private final CategoryApiMapper categoryMapper;
    private final ProductApiMapper productMapper;
    private final ProductOptionApiMapper productOptionMapper;

    public AdminCatalogController(
            CategoryService categoryService,
            ProductService productService,
            ProductOptionService productOptionService,
            CategoryApiMapper categoryMapper,
            ProductApiMapper productMapper,
            ProductOptionApiMapper productOptionMapper
    ) {
        this.categoryService = categoryService;
        this.productService = productService;
        this.productOptionService = productOptionService;
        this.categoryMapper = categoryMapper;
        this.productMapper = productMapper;
        this.productOptionMapper = productOptionMapper;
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

    @PostMapping(ApiPaths.PRODUCTS + "/{productId}/variants")
    @Operation(summary = "Create a product variant")
    public ResponseEntity<ApiResponse<ProductVariantResponse>> createVariant(
            @PathVariable Long productId,
            @Valid @RequestBody ProductVariantRequest request
    ) {
        ProductVariantResponse response = productOptionMapper.toResponse(productOptionService.createVariant(
                productId,
                request.name(),
                request.additionalPrice(),
                request.availableOrDefault(),
                request.displayOrder()
        ));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Product variant created", response));
    }

    @PutMapping(ApiPaths.PRODUCTS + "/{productId}/variants/{variantId}")
    @Operation(summary = "Update a product variant")
    public ApiResponse<ProductVariantResponse> updateVariant(
            @PathVariable Long productId,
            @PathVariable Long variantId,
            @Valid @RequestBody ProductVariantRequest request
    ) {
        return ApiResponse.success(
                "Product variant updated",
                productOptionMapper.toResponse(productOptionService.updateVariant(
                        productId,
                        variantId,
                        request.name(),
                        request.additionalPrice(),
                        request.availableOrDefault(),
                        request.displayOrder()
                ))
        );
    }

    @DeleteMapping(ApiPaths.PRODUCTS + "/{productId}/variants/{variantId}")
    @Operation(summary = "Deactivate a product variant")
    public ApiResponse<Void> deleteVariant(@PathVariable Long productId, @PathVariable Long variantId) {
        productOptionService.deactivateVariant(productId, variantId);
        return ApiResponse.success("Product variant deactivated", null);
    }

    @PostMapping(ApiPaths.PRODUCTS + "/{productId}/toppings")
    @Operation(summary = "Create a product topping")
    public ResponseEntity<ApiResponse<ProductToppingResponse>> createTopping(
            @PathVariable Long productId,
            @Valid @RequestBody ProductToppingRequest request
    ) {
        ProductToppingResponse response = productOptionMapper.toResponse(productOptionService.createTopping(
                productId,
                request.name(),
                request.additionalPrice(),
                request.requiredOrDefault(),
                request.availableOrDefault(),
                request.displayOrder()
        ));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Product topping created", response));
    }

    @PutMapping(ApiPaths.PRODUCTS + "/{productId}/toppings/{toppingId}")
    @Operation(summary = "Update a product topping")
    public ApiResponse<ProductToppingResponse> updateTopping(
            @PathVariable Long productId,
            @PathVariable Long toppingId,
            @Valid @RequestBody ProductToppingRequest request
    ) {
        return ApiResponse.success(
                "Product topping updated",
                productOptionMapper.toResponse(productOptionService.updateTopping(
                        productId,
                        toppingId,
                        request.name(),
                        request.additionalPrice(),
                        request.requiredOrDefault(),
                        request.availableOrDefault(),
                        request.displayOrder()
                ))
        );
    }

    @DeleteMapping(ApiPaths.PRODUCTS + "/{productId}/toppings/{toppingId}")
    @Operation(summary = "Deactivate a product topping")
    public ApiResponse<Void> deleteTopping(@PathVariable Long productId, @PathVariable Long toppingId) {
        productOptionService.deactivateTopping(productId, toppingId);
        return ApiResponse.success("Product topping deactivated", null);
    }
}
