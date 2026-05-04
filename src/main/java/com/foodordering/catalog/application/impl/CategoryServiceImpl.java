package com.foodordering.catalog.application.impl;

import com.foodordering.catalog.application.CategoryService;
import com.foodordering.catalog.domain.Category;
import com.foodordering.catalog.domain.CategoryNotFoundException;
import com.foodordering.catalog.domain.CategoryRepository;
import com.foodordering.shared.util.PageableFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CategoryServiceImpl implements CategoryService {

    private static final Sort CATEGORY_SORT = Sort.by(
            Sort.Order.asc("displayOrder"),
            Sort.Order.asc("id")
    );

    private final CategoryRepository categoryRepository;

    public CategoryServiceImpl(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Category> listPublicCategories(int page, int size) {
        return categoryRepository.findAllActive(PageableFactory.create(page, size, CATEGORY_SORT));
    }

    @Override
    @Transactional(readOnly = true)
    public Category getPublicCategory(Long categoryId) {
        return categoryRepository.findActiveById(categoryId)
                .orElseThrow(CategoryNotFoundException::new);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Category> listAdminCategories(int page, int size) {
        return categoryRepository.findAll(PageableFactory.create(page, size, CATEGORY_SORT));
    }

    @Override
    @Transactional(readOnly = true)
    public Category getAdminCategory(Long categoryId) {
        return categoryRepository.findById(categoryId)
                .orElseThrow(CategoryNotFoundException::new);
    }

    @Override
    @Transactional
    public Category createCategory(String name, String description, int displayOrder, boolean active) {
        return categoryRepository.save(Category.create(name, description, displayOrder, active));
    }

    @Override
    @Transactional
    public Category updateCategory(Long categoryId, String name, String description, int displayOrder, boolean active) {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(CategoryNotFoundException::new);
        return categoryRepository.save(category.update(name, description, displayOrder, active));
    }

    @Override
    @Transactional
    public void deactivateCategory(Long categoryId) {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(CategoryNotFoundException::new);
        categoryRepository.save(category.deactivate());
    }
}
