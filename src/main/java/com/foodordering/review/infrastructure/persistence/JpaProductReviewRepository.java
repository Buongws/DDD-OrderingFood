package com.foodordering.review.infrastructure.persistence;

import com.foodordering.review.domain.ProductReview;
import com.foodordering.review.domain.ProductReviewRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

@Repository
public class JpaProductReviewRepository implements ProductReviewRepository {

    private final SpringDataProductReviewRepository springDataRepository;
    private final ProductReviewPersistenceMapper mapper;

    public JpaProductReviewRepository(
            SpringDataProductReviewRepository springDataRepository,
            ProductReviewPersistenceMapper mapper
    ) {
        this.springDataRepository = springDataRepository;
        this.mapper = mapper;
    }

    @Override
    public boolean existsByProductIdAndUserId(Long productId, Long userId) {
        return springDataRepository.existsByProductIdAndUserId(productId, userId);
    }

    @Override
    public Page<ProductReview> findAllByProductId(Long productId, Pageable pageable) {
        return springDataRepository.findAllByProductId(productId, pageable).map(mapper::toDomain);
    }

    @Override
    public ProductReview save(ProductReview review) {
        return mapper.toDomain(springDataRepository.save(mapper.toEntity(review)));
    }
}
