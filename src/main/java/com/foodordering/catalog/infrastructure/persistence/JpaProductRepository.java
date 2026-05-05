package com.foodordering.catalog.infrastructure.persistence;

import com.foodordering.catalog.domain.Product;
import com.foodordering.catalog.domain.ProductRepository;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

@Repository
public class JpaProductRepository implements ProductRepository {

    private final SpringDataProductRepository springDataRepository;
    private final ProductPersistenceMapper mapper;

    public JpaProductRepository(SpringDataProductRepository springDataRepository, ProductPersistenceMapper mapper) {
        this.springDataRepository = springDataRepository;
        this.mapper = mapper;
    }

    @Override
    public Page<Product> findAll(Pageable pageable) {
        return springDataRepository.findAll(pageable).map(mapper::toDomain);
    }

    @Override
    public Page<Product> findAllPublic(Pageable pageable) {
        return springDataRepository.findAllPublic(pageable).map(mapper::toDomain);
    }

    @Override
    public Page<Product> searchPublic(Long categoryId, String keyword, Pageable pageable) {
        return springDataRepository.searchPublic(categoryId, keyword, pageable).map(mapper::toDomain);
    }

    @Override
    public Optional<Product> findById(Long id) {
        return springDataRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public Optional<Product> findPublicById(Long id) {
        return springDataRepository.findPublicById(id).map(mapper::toDomain);
    }

    @Override
    public Product save(Product product) {
        return mapper.toDomain(springDataRepository.save(mapper.toEntity(product)));
    }
}
