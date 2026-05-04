package com.foodordering.catalog.api;

import com.foodordering.catalog.api.dto.CategoryResponse;
import com.foodordering.catalog.api.dto.ProductDetailResponse;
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
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiPaths.CATALOG)
@Tag(name = "Catalog")
public class PublicCatalogController {

    private final CategoryService categoryService;
    private final ProductService productService;
    private final CategoryApiMapper categoryMapper;
    private final ProductApiMapper productMapper;

    public PublicCatalogController(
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
    @Operation(summary = "List active catalog categories")
    public ApiResponse<PageResponse<CategoryResponse>> listCategories(
            @RequestParam(defaultValue = "" + PageableFactory.DEFAULT_PAGE) int page,
            @RequestParam(defaultValue = "" + PageableFactory.DEFAULT_SIZE) int size
    ) {
        return ApiResponse.success(
                "Catalog categories",
                PageResponse.from(categoryService.listPublicCategories(page, size).map(categoryMapper::toResponse))
        );
    }

    @GetMapping(ApiPaths.CATEGORIES + "/{categoryId}")
    @Operation(summary = "Get an active catalog category")
    public ApiResponse<CategoryResponse> getCategory(@PathVariable Long categoryId) {
        return ApiResponse.success(
                "Catalog category",
                categoryMapper.toResponse(categoryService.getPublicCategory(categoryId))
        );
    }

    @GetMapping(ApiPaths.PRODUCTS)
    @Operation(summary = "List available catalog products")
    public ApiResponse<PageResponse<ProductResponse>> listProducts(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "" + PageableFactory.DEFAULT_PAGE) int page,
            @RequestParam(defaultValue = "" + PageableFactory.DEFAULT_SIZE) int size
    ) {
        return ApiResponse.success(
                "Catalog products",
                PageResponse.from(productService.searchPublicProducts(categoryId, keyword, page, size)
                        .map(productMapper::toResponse))
        );
    }

    @GetMapping(ApiPaths.PRODUCTS + "/{productId}")
    @Operation(summary = "Get an available catalog product")
    public ApiResponse<ProductDetailResponse> getProduct(@PathVariable Long productId) {
        return ApiResponse.success(
                "Catalog product",
                productMapper.toDetailResponse(productService.getPublicProductDetails(productId))
        );
    }
}
