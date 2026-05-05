package com.foodordering.promotion.application;

import com.foodordering.promotion.domain.Coupon;
import com.foodordering.promotion.domain.CouponDiscount;
import com.foodordering.promotion.domain.CouponUsage;
import com.foodordering.promotion.domain.DiscountType;
import java.math.BigDecimal;
import java.time.Instant;
import org.springframework.data.domain.Page;

public interface PromotionService {

    Page<Coupon> listAdminCoupons(int page, int size);

    Coupon getAdminCoupon(Long couponId);

    Coupon createCoupon(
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
    );

    Coupon updateCoupon(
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
    );

    void deactivateCoupon(Long couponId);

    CouponDiscount validateCurrentCart(String email, String code);

    CouponDiscount validateForOrder(Long userId, String code, BigDecimal subtotal);

    CouponUsage recordUsage(Long userId, Long orderId, CouponDiscount discount);

    Page<CouponUsage> listCurrentUserUsages(String email, int page, int size);
}
