package com.foodordering.catalog.infrastructure.persistence;

import com.foodordering.catalog.domain.ProductVariant;
import com.foodordering.catalog.domain.ProductVariantRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
public class JpaProductVariantRepository implements ProductVariantRepository {

    private final SpringDataProductVariantRepository springDataRepository;
    private final ProductVariantPersistenceMapper mapper;

    public JpaProductVariantRepository(
            SpringDataProductVariantRepository springDataRepository,
            ProductVariantPersistenceMapper mapper
    ) {
        this.springDataRepository = springDataRepository;
        this.mapper = mapper;
    }

    @Override
    public List<ProductVariant> findAllByProductId(Long productId) {
        return springDataRepository.findAllByProductIdOrderByDisplayOrderAscIdAsc(productId)
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public List<ProductVariant> findAllAvailableByProductId(Long productId) {
        return springDataRepository.findAllByProductIdAndAvailableTrueOrderByDisplayOrderAscIdAsc(productId)
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public Optional<ProductVariant> findByIdAndProductId(Long id, Long productId) {
        return springDataRepository.findByIdAndProductId(id, productId)
                .map(mapper::toDomain);
    }

    @Override
    public ProductVariant save(ProductVariant variant) {
        return mapper.toDomain(springDataRepository.save(mapper.toEntity(variant)));
    }
}
