package com.foodordering.review.api;

import com.foodordering.review.api.dto.CreateReviewRequest;
import com.foodordering.review.api.dto.ProductReviewResponse;
import com.foodordering.review.api.mapper.ProductReviewApiMapper;
import com.foodordering.review.application.ProductReviewService;
import com.foodordering.shared.api.ApiResponse;
import com.foodordering.shared.api.PageResponse;
import com.foodordering.shared.constants.ApiPaths;
import com.foodordering.shared.util.PageableFactory;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.security.Principal;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiPaths.PRODUCT_REVIEWS)
@Tag(name = "Product reviews")
public class ProductReviewController {

    private final ProductReviewService reviewService;
    private final ProductReviewApiMapper mapper;

    public ProductReviewController(ProductReviewService reviewService, ProductReviewApiMapper mapper) {
        this.reviewService = reviewService;
        this.mapper = mapper;
    }

    @PostMapping
    @PreAuthorize("hasRole('CUSTOMER')")
    @Operation(summary = "Create a review for a purchased product")
    public ResponseEntity<ApiResponse<ProductReviewResponse>> create(
            Principal principal,
            @PathVariable Long productId,
            @Valid @RequestBody CreateReviewRequest request
    ) {
        ProductReviewResponse response = mapper.toResponse(reviewService.createReview(
                principal.getName(),
                productId,
                request.rating(),
                request.comment()
        ));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Product review created", response));
    }

    @GetMapping
    @Operation(summary = "List public product reviews")
    public ApiResponse<PageResponse<ProductReviewResponse>> list(
            @PathVariable Long productId,
            @RequestParam(defaultValue = "" + PageableFactory.DEFAULT_PAGE) int page,
            @RequestParam(defaultValue = "" + PageableFactory.DEFAULT_SIZE) int size
    ) {
        return ApiResponse.success(
                "Product reviews",
                PageResponse.from(reviewService.listProductReviews(productId, page, size).map(mapper::toResponse))
        );
    }
}
