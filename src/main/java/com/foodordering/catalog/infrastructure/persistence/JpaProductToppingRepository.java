package com.foodordering.catalog.infrastructure.persistence;

import com.foodordering.catalog.domain.ProductTopping;
import com.foodordering.catalog.domain.ProductToppingRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
public class JpaProductToppingRepository implements ProductToppingRepository {

    private final SpringDataProductToppingRepository springDataRepository;
    private final ProductToppingPersistenceMapper mapper;

    public JpaProductToppingRepository(
            SpringDataProductToppingRepository springDataRepository,
            ProductToppingPersistenceMapper mapper
    ) {
        this.springDataRepository = springDataRepository;
        this.mapper = mapper;
    }

    @Override
    public List<ProductTopping> findAllByProductId(Long productId) {
        return springDataRepository.findAllByProductIdOrderByDisplayOrderAscIdAsc(productId)
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public List<ProductTopping> findAllAvailableByProductId(Long productId) {
        return springDataRepository.findAllByProductIdAndAvailableTrueOrderByDisplayOrderAscIdAsc(productId)
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public Optional<ProductTopping> findByIdAndProductId(Long id, Long productId) {
        return springDataRepository.findByIdAndProductId(id, productId)
                .map(mapper::toDomain);
    }

    @Override
    public ProductTopping save(ProductTopping topping) {
        return mapper.toDomain(springDataRepository.save(mapper.toEntity(topping)));
    }
}
