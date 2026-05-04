package com.foodordering.cart.application;

import com.foodordering.cart.domain.CartDetails;
import java.util.List;

public interface CartService {

    CartDetails getCart(String email);

    CartDetails addItem(String email, Long productId, Long variantId, List<Long> toppingIds, int quantity);

    CartDetails updateItemQuantity(String email, Long itemId, int quantity);

    CartDetails removeItem(String email, Long itemId);
}
