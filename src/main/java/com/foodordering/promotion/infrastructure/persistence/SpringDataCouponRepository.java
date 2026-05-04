package com.foodordering.promotion.infrastructure.persistence;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataCouponRepository extends JpaRepository<CouponEntity, Long> {

    Optional<CouponEntity> findByNormalizedCode(String normalizedCode);
}
