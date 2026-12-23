package com.example.Blog.category.internal.service;

import com.example.Blog.category.internal.dto.CategoryResponse;
import com.example.Blog.category.internal.dto.CreateCategoryRequest;

import java.util.List;
import java.util.UUID;

public interface CategoryService {
    List<CategoryResponse> listCategories();
    CategoryResponse createCategory(CreateCategoryRequest request);
    void deleteCategory(UUID id);
}
