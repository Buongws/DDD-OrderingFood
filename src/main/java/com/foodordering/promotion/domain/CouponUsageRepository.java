package com.foodordering.promotion.domain;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface CouponUsageRepository {

    Page<CouponUsage> findAllByUserId(Long userId, Pageable pageable);

    long countByCouponId(Long couponId);

    long countByCouponIdAndUserId(Long couponId, Long userId);

    CouponUsage save(CouponUsage usage);
}
