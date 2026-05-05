package com.foodordering.cart.application.impl;

import com.foodordering.cart.application.CartService;
import com.foodordering.cart.domain.Cart;
import com.foodordering.cart.domain.CartDetails;
import com.foodordering.cart.domain.CartItem;
import com.foodordering.cart.domain.CartItemDetails;
import com.foodordering.cart.domain.CartRepository;
import com.foodordering.cart.domain.InvalidCartOperationException;
import com.foodordering.catalog.domain.Product;
import com.foodordering.catalog.domain.ProductNotFoundException;
import com.foodordering.catalog.domain.ProductRepository;
import com.foodordering.catalog.domain.ProductTopping;
import com.foodordering.catalog.domain.ProductToppingRepository;
import com.foodordering.catalog.domain.ProductVariant;
import com.foodordering.catalog.domain.ProductVariantRepository;
import com.foodordering.identity.domain.User;
import com.foodordering.identity.domain.UserNotFoundException;
import com.foodordering.identity.domain.UserRepository;
import com.foodordering.shared.util.EmailNormalizer;
import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CartServiceImpl implements CartService {

    private final UserRepository userRepository;
    private final CartRepository cartRepository;
    private final ProductRepository productRepository;
    private final ProductVariantRepository variantRepository;
    private final ProductToppingRepository toppingRepository;

    public CartServiceImpl(
            UserRepository userRepository,
            CartRepository cartRepository,
            ProductRepository productRepository,
            ProductVariantRepository variantRepository,
            ProductToppingRepository toppingRepository
    ) {
        this.userRepository = userRepository;
        this.cartRepository = cartRepository;
        this.productRepository = productRepository;
        this.variantRepository = variantRepository;
        this.toppingRepository = toppingRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public CartDetails getCart(String email) {
        User user = currentUser(email);
        Cart cart = cartRepository.findByUserId(user.id())
                .orElseGet(() -> Cart.create(user.id()));
        return details(cart);
    }

    @Override
    @Transactional
    public CartDetails addItem(String email, Long productId, Long variantId, List<Long> toppingIds, int quantity) {
        User user = currentUser(email);
        validateSelection(productId, variantId, toppingIds);
        Cart cart = cartRepository.findByUserId(user.id())
                .orElseGet(() -> Cart.create(user.id()));
        return details(cartRepository.save(cart.addOrIncrementItem(productId, variantId, toppingIds, quantity)));
    }

    @Override
    @Transactional
    public CartDetails updateItemQuantity(String email, Long itemId, int quantity) {
        User user = currentUser(email);
        Cart cart = cartRepository.findByUserId(user.id())
                .orElseGet(() -> Cart.create(user.id()));
        return details(cartRepository.save(cart.updateItemQuantity(itemId, quantity)));
    }

    @Override
    @Transactional
    public CartDetails removeItem(String email, Long itemId) {
        User user = currentUser(email);
        Cart cart = cartRepository.findByUserId(user.id())
                .orElseGet(() -> Cart.create(user.id()));
        return details(cartRepository.save(cart.removeItem(itemId)));
    }

    private void validateSelection(Long productId, Long variantId, List<Long> toppingIds) {
        Product product = productRepository.findPublicById(productId)
                .orElseThrow(ProductNotFoundException::new);
        List<ProductTopping> availableToppings = toppingRepository.findAllAvailableByProductId(product.id());

        if (variantId != null) {
            ProductVariant variant = variantRepository.findByIdAndProductId(variantId, product.id())
                    .orElseThrow(() -> new InvalidCartOperationException("Product variant is not available for this product"));
            if (!variant.available()) {
                throw new InvalidCartOperationException("Product variant is not available");
            }
        }

        List<Long> selectedToppingIds = normalizeToppingIds(toppingIds);
        Set<Long> availableToppingIds = availableToppings.stream()
                .map(ProductTopping::id)
                .collect(Collectors.toSet());
        for (Long toppingId : selectedToppingIds) {
            if (!availableToppingIds.contains(toppingId)) {
                throw new InvalidCartOperationException("Product topping is not available for this product");
            }
        }

        List<Long> missingRequiredToppingIds = availableToppings.stream()
                .filter(ProductTopping::required)
                .map(ProductTopping::id)
                .filter(requiredToppingId -> !selectedToppingIds.contains(requiredToppingId))
                .toList();
        if (!missingRequiredToppingIds.isEmpty()) {
            throw new InvalidCartOperationException("Required product toppings must be selected");
        }
    }

    private CartDetails details(Cart cart) {
        List<CartItemDetails> items = cart.items()
                .stream()
                .map(this::itemDetails)
                .toList();
        BigDecimal total = items.stream()
                .map(CartItemDetails::subtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return new CartDetails(cart.id(), cart.userId(), items, total);
    }

    private CartItemDetails itemDetails(CartItem item) {
        Product product = productRepository.findPublicById(item.productId())
                .orElseThrow(ProductNotFoundException::new);
        ProductVariant variant = null;
        if (item.variantId() != null) {
            variant = variantRepository.findByIdAndProductId(item.variantId(), item.productId())
                    .filter(ProductVariant::available)
                    .orElseThrow(() -> new InvalidCartOperationException("Product variant is not available"));
        }

        Map<Long, ProductTopping> availableToppings = toppingRepository.findAllAvailableByProductId(item.productId())
                .stream()
                .collect(Collectors.toMap(ProductTopping::id, Function.identity()));
        List<ProductTopping> toppings = item.toppingIds()
                .stream()
                .map(availableToppings::get)
                .filter(Objects::nonNull)
                .sorted(Comparator.comparing(ProductTopping::displayOrder).thenComparing(ProductTopping::id))
                .toList();
        if (toppings.size() != item.toppingIds().size()) {
            throw new InvalidCartOperationException("Product topping is not available");
        }

        BigDecimal unitPrice = product.basePrice();
        if (variant != null) {
            unitPrice = unitPrice.add(variant.additionalPrice());
        }
        unitPrice = toppings.stream()
                .map(ProductTopping::additionalPrice)
                .reduce(unitPrice, BigDecimal::add);
        BigDecimal subtotal = unitPrice.multiply(BigDecimal.valueOf(item.quantity()));
        return new CartItemDetails(item, product, variant, toppings, unitPrice, subtotal);
    }

    private User currentUser(String email) {
        return userRepository.findByEmail(EmailNormalizer.normalize(email))
                .orElseThrow(() -> new UserNotFoundException(email));
    }

    private List<Long> normalizeToppingIds(List<Long> toppingIds) {
        if (toppingIds == null) {
            return List.of();
        }
        return toppingIds.stream()
                .filter(Objects::nonNull)
                .distinct()
                .sorted()
                .toList();
    }
}
