package com.foodordering.promotion.infrastructure.persistence;

import com.foodordering.promotion.domain.Coupon;
import org.springframework.stereotype.Component;

@Component
public class CouponPersistenceMapper {

    CouponEntity toEntity(Coupon coupon) {
        CouponEntity entity = new CouponEntity();
        entity.setId(coupon.id());
        entity.setCode(coupon.code());
        entity.setNormalizedCode(coupon.normalizedCode());
        entity.setDiscountType(coupon.discountType());
        entity.setDiscountValue(coupon.discountValue());
        entity.setMinimumOrderAmount(coupon.minimumOrderAmount());
        entity.setMaximumDiscountAmount(coupon.maximumDiscountAmount());
        entity.setTotalUsageLimit(coupon.totalUsageLimit());
        entity.setPerUserUsageLimit(coupon.perUserUsageLimit());
        entity.setStartsAt(coupon.startsAt());
        entity.setEndsAt(coupon.endsAt());
        entity.setActive(coupon.active());
        entity.setCreatedAt(coupon.createdAt());
        entity.setUpdatedAt(coupon.updatedAt());
        return entity;
    }

    Coupon toDomain(CouponEntity entity) {
        return new Coupon(
                entity.getId(),
                entity.getCode(),
                entity.getNormalizedCode(),
                entity.getDiscountType(),
                entity.getDiscountValue(),
                entity.getMinimumOrderAmount(),
                entity.getMaximumDiscountAmount(),
                entity.getTotalUsageLimit(),
                entity.getPerUserUsageLimit(),
                entity.getStartsAt(),
                entity.getEndsAt(),
                entity.isActive(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }
}
