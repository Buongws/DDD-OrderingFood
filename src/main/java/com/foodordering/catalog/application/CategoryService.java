package com.foodordering.catalog.application;

import com.foodordering.catalog.domain.Category;
import org.springframework.data.domain.Page;

public interface CategoryService {

    Page<Category> listPublicCategories(int page, int size);

    Category getPublicCategory(Long categoryId);

    Page<Category> listAdminCategories(int page, int size);

    Category getAdminCategory(Long categoryId);

    Category createCategory(String name, String description, int displayOrder, boolean active);

    Category updateCategory(Long categoryId, String name, String description, int displayOrder, boolean active);

    void deactivateCategory(Long categoryId);
}
