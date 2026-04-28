package com.foodordering.catalog.infrastructure.persistence;

import com.foodordering.catalog.domain.Category;
import org.springframework.stereotype.Component;

@Component
public class CategoryPersistenceMapper {

    CategoryEntity toEntity(Category category) {
        CategoryEntity entity = new CategoryEntity();
        entity.setId(category.id());
        entity.setName(category.name());
        entity.setDescription(category.description());
        entity.setDisplayOrder(category.displayOrder());
        entity.setActive(category.active());
        entity.setCreatedAt(category.createdAt());
        entity.setUpdatedAt(category.updatedAt());
        return entity;
    }

    Category toDomain(CategoryEntity entity) {
        return new Category(
                entity.getId(),
                entity.getName(),
                entity.getDescription(),
                entity.getDisplayOrder(),
                entity.isActive(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }
}
