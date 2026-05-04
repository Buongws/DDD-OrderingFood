package com.foodordering.promotion.domain;

import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface CouponRepository {

    Page<Coupon> findAll(Pageable pageable);

    Optional<Coupon> findById(Long id);

    Optional<Coupon> findByNormalizedCode(String normalizedCode);

    Coupon save(Coupon coupon);
}
