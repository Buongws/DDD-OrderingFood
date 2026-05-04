package com.foodordering.promotion.infrastructure.persistence;

import com.foodordering.promotion.domain.CouponUsage;
import com.foodordering.promotion.domain.CouponUsageRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

@Repository
public class JpaCouponUsageRepository implements CouponUsageRepository {

    private final SpringDataCouponUsageRepository springDataRepository;
    private final CouponUsagePersistenceMapper mapper;

    public JpaCouponUsageRepository(SpringDataCouponUsageRepository springDataRepository, CouponUsagePersistenceMapper mapper) {
        this.springDataRepository = springDataRepository;
        this.mapper = mapper;
    }

    @Override
    public Page<CouponUsage> findAllByUserId(Long userId, Pageable pageable) {
        return springDataRepository.findAllByUserId(userId, pageable).map(mapper::toDomain);
    }

    @Override
    public long countByCouponId(Long couponId) {
        return springDataRepository.countByCouponId(couponId);
    }

    @Override
    public long countByCouponIdAndUserId(Long couponId, Long userId) {
        return springDataRepository.countByCouponIdAndUserId(couponId, userId);
    }

    @Override
    public CouponUsage save(CouponUsage usage) {
        return mapper.toDomain(springDataRepository.save(mapper.toEntity(usage)));
    }
}
