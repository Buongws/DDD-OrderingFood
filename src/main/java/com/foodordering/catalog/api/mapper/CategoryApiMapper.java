package com.foodordering.catalog.api.mapper;

import com.foodordering.catalog.api.dto.CategoryResponse;
import com.foodordering.catalog.domain.Category;
import org.springframework.stereotype.Component;

@Component
public class CategoryApiMapper {

    public CategoryResponse toResponse(Category category) {
        return new CategoryResponse(
                category.id(),
                category.name(),
                category.description(),
                category.displayOrder(),
                category.active(),
                category.createdAt(),
                category.updatedAt()
        );
    }
}
