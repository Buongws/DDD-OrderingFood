package com.foodordering.catalog.infrastructure.persistence;

import com.foodordering.catalog.domain.Category;
import com.foodordering.catalog.domain.CategoryRepository;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

@Repository
public class JpaCategoryRepository implements CategoryRepository {

    private final SpringDataCategoryRepository springDataRepository;
    private final CategoryPersistenceMapper mapper;

    public JpaCategoryRepository(SpringDataCategoryRepository springDataRepository, CategoryPersistenceMapper mapper) {
        this.springDataRepository = springDataRepository;
        this.mapper = mapper;
    }

    @Override
    public Page<Category> findAll(Pageable pageable) {
        return springDataRepository.findAll(pageable).map(mapper::toDomain);
    }

    @Override
    public Page<Category> findAllActive(Pageable pageable) {
        return springDataRepository.findAllByActiveTrue(pageable).map(mapper::toDomain);
    }

    @Override
    public Optional<Category> findById(Long id) {
        return springDataRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public Optional<Category> findActiveById(Long id) {
        return springDataRepository.findByIdAndActiveTrue(id).map(mapper::toDomain);
    }

    @Override
    public boolean existsActiveById(Long id) {
        return springDataRepository.existsByIdAndActiveTrue(id);
    }

    @Override
    public Category save(Category category) {
        return mapper.toDomain(springDataRepository.save(mapper.toEntity(category)));
    }
}
