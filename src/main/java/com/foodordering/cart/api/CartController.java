package com.foodordering.cart.api;

import com.foodordering.cart.api.dto.AddCartItemRequest;
import com.foodordering.cart.api.dto.CartResponse;
import com.foodordering.cart.api.dto.UpdateCartItemRequest;
import com.foodordering.cart.api.mapper.CartApiMapper;
import com.foodordering.cart.application.CartService;
import com.foodordering.shared.api.ApiResponse;
import com.foodordering.shared.constants.ApiPaths;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.security.Principal;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiPaths.CART)
@Tag(name = "Cart")
public class CartController {

    private final CartService cartService;
    private final CartApiMapper mapper;

    public CartController(CartService cartService, CartApiMapper mapper) {
        this.cartService = cartService;
        this.mapper = mapper;
    }

    @GetMapping
    @Operation(summary = "Return the current customer's cart")
    public ApiResponse<CartResponse> getCart(Principal principal) {
        return ApiResponse.success("Customer cart", mapper.toResponse(cartService.getCart(principal.getName())));
    }

    @PostMapping("/items")
    @Operation(summary = "Add an item to the current customer's cart")
    public ResponseEntity<ApiResponse<CartResponse>> addItem(
            Principal principal,
            @Valid @RequestBody AddCartItemRequest request
    ) {
        CartResponse response = mapper.toResponse(cartService.addItem(
                principal.getName(),
                request.productId(),
                request.variantId(),
                request.toppingIdsOrEmpty(),
                request.quantity()
        ));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Cart item added", response));
    }

    @PatchMapping("/items/{itemId}")
    @Operation(summary = "Update a cart item quantity")
    public ApiResponse<CartResponse> updateItem(
            Principal principal,
            @PathVariable Long itemId,
            @Valid @RequestBody UpdateCartItemRequest request
    ) {
        return ApiResponse.success(
                "Cart item updated",
                mapper.toResponse(cartService.updateItemQuantity(principal.getName(), itemId, request.quantity()))
        );
    }

    @DeleteMapping("/items/{itemId}")
    @Operation(summary = "Remove an item from the current customer's cart")
    public ApiResponse<CartResponse> removeItem(Principal principal, @PathVariable Long itemId) {
        return ApiResponse.success(
                "Cart item removed",
                mapper.toResponse(cartService.removeItem(principal.getName(), itemId))
        );
    }
}
