package com.foodordering.promotion.infrastructure.persistence;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataCouponUsageRepository extends JpaRepository<CouponUsageEntity, Long> {

    Page<CouponUsageEntity> findAllByUserId(Long userId, Pageable pageable);

    long countByCouponId(Long couponId);

    long countByCouponIdAndUserId(Long couponId, Long userId);
}
