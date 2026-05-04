package com.foodordering.promotion.api.mapper;

import com.foodordering.catalog.domain.Product;
import com.foodordering.promotion.api.dto.CouponResponse;
import com.foodordering.promotion.api.dto.CouponSummaryResponse;
import com.foodordering.promotion.api.dto.CouponUsageResponse;
import com.foodordering.promotion.api.dto.CouponValidationResponse;
import com.foodordering.promotion.domain.Coupon;
import com.foodordering.promotion.domain.CouponDiscount;
import com.foodordering.promotion.domain.CouponUsage;
import org.springframework.stereotype.Component;

@Component
public class PromotionApiMapper {

    public CouponResponse toResponse(Coupon coupon) {
        return new CouponResponse(
                coupon.id(),
                coupon.code(),
                coupon.discountType(),
                coupon.discountValue(),
                coupon.minimumOrderAmount(),
                coupon.maximumDiscountAmount(),
                coupon.totalUsageLimit(),
                coupon.perUserUsageLimit(),
                coupon.startsAt(),
                coupon.endsAt(),
                coupon.active(),
                coupon.createdAt(),
                coupon.updatedAt()
        );
    }

    public CouponSummaryResponse toSummaryResponse(Coupon coupon) {
        return new CouponSummaryResponse(
                coupon.id(),
                coupon.code(),
                coupon.discountType(),
                coupon.discountValue()
        );
    }

    public CouponValidationResponse toValidationResponse(CouponDiscount discount) {
        return new CouponValidationResponse(
                discount.subtotal(),
                discount.discountAmount(),
                discount.finalTotal(),
                Product.CURRENCY,
                toSummaryResponse(discount.coupon())
        );
    }

    public CouponUsageResponse toUsageResponse(CouponUsage usage) {
        return new CouponUsageResponse(
                usage.id(),
                usage.couponId(),
                usage.couponCode(),
                usage.orderId(),
                usage.orderSubtotal(),
                usage.discountAmount(),
                usage.finalTotal(),
                usage.usedAt()
        );
    }
}
