package com.example.Blog.category.internal.service.impl;

import com.example.Blog.category.internal.domain.entity.Category;
import com.example.Blog.category.internal.dto.CategoryResponse;
import com.example.Blog.category.internal.dto.CreateCategoryRequest;
import com.example.Blog.category.internal.mapper.CategoryMapper;
import com.example.Blog.category.internal.repository.CategoryRepository;
import com.example.Blog.category.internal.service.CategoryService;
import com.example.Blog.common.api.PostUsagePort;
import com.example.Blog.common.exception.ResourceConflictException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;
    private final PostUsagePort postUsagePort;

    @Override
    public List<CategoryResponse> listCategories() {
        return categoryRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public CategoryResponse createCategory(CreateCategoryRequest request) {
        if (categoryRepository.existsByNameIgnoreCase(request.getName())) {
            throw new IllegalArgumentException("Category already exists with name: " + request.getName());
        }
        Category saved = categoryRepository.save(categoryMapper.toEntity(request));
        return categoryMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public void deleteCategory(UUID id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Category not found with id: " + id));
        if (postUsagePort.existsByCategoryId(id)) {
            throw new ResourceConflictException("Category has post associated with it");
        }
        categoryRepository.delete(category);
    }

    private CategoryResponse toResponse(Category category) {
        CategoryResponse response = categoryMapper.toResponse(category);
        response.setPostCount(postUsagePort.countPublishedByCategoryId(category.getId()));
        return response;
    }
}
