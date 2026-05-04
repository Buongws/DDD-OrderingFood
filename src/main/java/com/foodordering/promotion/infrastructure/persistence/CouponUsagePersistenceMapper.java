package com.foodordering.promotion.infrastructure.persistence;

import com.foodordering.promotion.domain.CouponUsage;
import org.springframework.stereotype.Component;

@Component
public class CouponUsagePersistenceMapper {

    CouponUsageEntity toEntity(CouponUsage usage) {
        CouponUsageEntity entity = new CouponUsageEntity();
        entity.setId(usage.id());
        entity.setCouponId(usage.couponId());
        entity.setCouponCode(usage.couponCode());
        entity.setUserId(usage.userId());
        entity.setOrderId(usage.orderId());
        entity.setOrderSubtotal(usage.orderSubtotal());
        entity.setDiscountAmount(usage.discountAmount());
        entity.setFinalTotal(usage.finalTotal());
        entity.setUsedAt(usage.usedAt());
        return entity;
    }

    CouponUsage toDomain(CouponUsageEntity entity) {
        return new CouponUsage(
                entity.getId(),
                entity.getCouponId(),
                entity.getCouponCode(),
                entity.getUserId(),
                entity.getOrderId(),
                entity.getOrderSubtotal(),
                entity.getDiscountAmount(),
                entity.getFinalTotal(),
                entity.getUsedAt()
        );
    }
}
