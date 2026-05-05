package com.foodordering.promotion.application.impl;

import com.foodordering.cart.domain.Cart;
import com.foodordering.cart.domain.CartItem;
import com.foodordering.cart.domain.CartRepository;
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
import com.foodordering.promotion.application.PromotionService;
import com.foodordering.promotion.domain.Coupon;
import com.foodordering.promotion.domain.CouponDiscount;
import com.foodordering.promotion.domain.CouponNotFoundException;
import com.foodordering.promotion.domain.CouponRepository;
import com.foodordering.promotion.domain.CouponUsage;
import com.foodordering.promotion.domain.CouponUsageRepository;
import com.foodordering.promotion.domain.DiscountType;
import com.foodordering.promotion.domain.DuplicateCouponCodeException;
import com.foodordering.promotion.domain.InvalidCouponOperationException;
import com.foodordering.shared.util.EmailNormalizer;
import com.foodordering.shared.util.PageableFactory;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PromotionServiceImpl implements PromotionService {

    private static final Sort COUPON_SORT = Sort.by(
            Sort.Order.desc("createdAt"),
            Sort.Order.desc("id")
    );
    private static final Sort USAGE_SORT = Sort.by(
            Sort.Order.desc("usedAt"),
            Sort.Order.desc("id")
    );

    private final CouponRepository couponRepository;
    private final CouponUsageRepository usageRepository;
    private final UserRepository userRepository;
    private final CartRepository cartRepository;
    private final ProductRepository productRepository;
    private final ProductVariantRepository variantRepository;
    private final ProductToppingRepository toppingRepository;

    public PromotionServiceImpl(
            CouponRepository couponRepository,
            CouponUsageRepository usageRepository,
            UserRepository userRepository,
            CartRepository cartRepository,
            ProductRepository productRepository,
            ProductVariantRepository variantRepository,
            ProductToppingRepository toppingRepository
    ) {
        this.couponRepository = couponRepository;
        this.usageRepository = usageRepository;
        this.userRepository = userRepository;
        this.cartRepository = cartRepository;
        this.productRepository = productRepository;
        this.variantRepository = variantRepository;
        this.toppingRepository = toppingRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Coupon> listAdminCoupons(int page, int size) {
        return couponRepository.findAll(PageableFactory.create(page, size, COUPON_SORT));
    }

    @Override
    @Transactional(readOnly = true)
    public Coupon getAdminCoupon(Long couponId) {
        return couponRepository.findById(couponId).orElseThrow(CouponNotFoundException::new);
    }

    @Override
    @Transactional
    public Coupon createCoupon(
            String code,
            DiscountType discountType,
            BigDecimal discountValue,
            BigDecimal minimumOrderAmount,
            BigDecimal maximumDiscountAmount,
            Integer totalUsageLimit,
            Integer perUserUsageLimit,
            Instant startsAt,
            Instant endsAt,
            boolean active
    ) {
        assertUniqueCode(code, null);
        return couponRepository.save(Coupon.create(
                code,
                discountType,
                discountValue,
                minimumOrderAmount,
                maximumDiscountAmount,
                totalUsageLimit,
                perUserUsageLimit,
                startsAt,
                endsAt,
                active
        ));
    }

    @Override
    @Transactional
    public Coupon updateCoupon(
            Long couponId,
            String code,
            DiscountType discountType,
            BigDecimal discountValue,
            BigDecimal minimumOrderAmount,
            BigDecimal maximumDiscountAmount,
            Integer totalUsageLimit,
            Integer perUserUsageLimit,
            Instant startsAt,
            Instant endsAt,
            boolean active
    ) {
        Coupon coupon = couponRepository.findById(couponId).orElseThrow(CouponNotFoundException::new);
        assertUniqueCode(code, couponId);
        return couponRepository.save(coupon.update(
                code,
                discountType,
                discountValue,
                minimumOrderAmount,
                maximumDiscountAmount,
                totalUsageLimit,
                perUserUsageLimit,
                startsAt,
                endsAt,
                active
        ));
    }

    @Override
    @Transactional
    public void deactivateCoupon(Long couponId) {
        Coupon coupon = couponRepository.findById(couponId).orElseThrow(CouponNotFoundException::new);
        couponRepository.save(coupon.deactivate());
    }

    @Override
    @Transactional(readOnly = true)
    public CouponDiscount validateCurrentCart(String email, String code) {
        User user = currentUser(email);
        Cart cart = cartRepository.findByUserId(user.id())
                .orElseThrow(() -> new InvalidCouponOperationException("Cart is empty"));
        if (cart.items().isEmpty()) {
            throw new InvalidCouponOperationException("Cart is empty");
        }
        return validateForUserAndSubtotal(user.id(), code, cartSubtotal(cart));
    }

    @Override
    @Transactional(readOnly = true)
    public CouponDiscount validateForOrder(Long userId, String code, BigDecimal subtotal) {
        return validateForUserAndSubtotal(userId, code, subtotal);
    }

    @Override
    @Transactional
    public CouponUsage recordUsage(Long userId, Long orderId, CouponDiscount discount) {
        return usageRepository.save(CouponUsage.create(userId, orderId, discount));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CouponUsage> listCurrentUserUsages(String email, int page, int size) {
        User user = currentUser(email);
        return usageRepository.findAllByUserId(user.id(), PageableFactory.create(page, size, USAGE_SORT));
    }

    private CouponDiscount validateForUserAndSubtotal(Long userId, String code, BigDecimal subtotal) {
        Coupon coupon = couponRepository.findByNormalizedCode(Coupon.normalizeCode(code))
                .orElseThrow(CouponNotFoundException::new);
        return coupon.validateAndCalculate(
                subtotal,
                usageRepository.countByCouponId(coupon.id()),
                usageRepository.countByCouponIdAndUserId(coupon.id(), userId),
                Instant.now()
        );
    }

    private BigDecimal cartSubtotal(Cart cart) {
        return cart.items().stream()
                .map(this::itemSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal itemSubtotal(CartItem item) {
        Product product = productRepository.findPublicById(item.productId())
                .orElseThrow(ProductNotFoundException::new);
        BigDecimal unitPrice = product.basePrice();
        if (item.variantId() != null) {
            ProductVariant variant = variantRepository.findByIdAndProductId(item.variantId(), product.id())
                    .filter(ProductVariant::available)
                    .orElseThrow(() -> new InvalidCouponOperationException("Product variant is not available"));
            unitPrice = unitPrice.add(variant.additionalPrice());
        }
        Map<Long, ProductTopping> availableToppings = toppingRepository.findAllAvailableByProductId(product.id())
                .stream()
                .collect(Collectors.toMap(ProductTopping::id, Function.identity()));
        BigDecimal toppingTotal = item.toppingIds()
                .stream()
                .map(availableToppings::get)
                .filter(Objects::nonNull)
                .map(ProductTopping::additionalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        if (availableToppings.keySet().stream().filter(item.toppingIds()::contains).count() != item.toppingIds().size()) {
            throw new InvalidCouponOperationException("Product topping is not available");
        }
        return unitPrice.add(toppingTotal).multiply(BigDecimal.valueOf(item.quantity()));
    }

    private void assertUniqueCode(String code, Long currentCouponId) {
        couponRepository.findByNormalizedCode(Coupon.normalizeCode(code))
                .filter(existing -> !existing.id().equals(currentCouponId))
                .ifPresent(existing -> {
                    throw new DuplicateCouponCodeException(code);
                });
    }

    private User currentUser(String email) {
        return userRepository.findByEmail(EmailNormalizer.normalize(email))
                .orElseThrow(() -> new UserNotFoundException(email));
    }
}
