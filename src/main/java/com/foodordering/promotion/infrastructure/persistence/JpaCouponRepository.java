package com.foodordering.promotion.infrastructure.persistence;

import com.foodordering.promotion.domain.Coupon;
import com.foodordering.promotion.domain.CouponRepository;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

@Repository
public class JpaCouponRepository implements CouponRepository {

    private final SpringDataCouponRepository springDataRepository;
    private final CouponPersistenceMapper mapper;

    public JpaCouponRepository(SpringDataCouponRepository springDataRepository, CouponPersistenceMapper mapper) {
        this.springDataRepository = springDataRepository;
        this.mapper = mapper;
    }

    @Override
    public Page<Coupon> findAll(Pageable pageable) {
        return springDataRepository.findAll(pageable).map(mapper::toDomain);
    }

    @Override
    public Optional<Coupon> findById(Long id) {
        return springDataRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public Optional<Coupon> findByNormalizedCode(String normalizedCode) {
        return springDataRepository.findByNormalizedCode(normalizedCode).map(mapper::toDomain);
    }

    @Override
    public Coupon save(Coupon coupon) {
        return mapper.toDomain(springDataRepository.save(mapper.toEntity(coupon)));
    }
}
