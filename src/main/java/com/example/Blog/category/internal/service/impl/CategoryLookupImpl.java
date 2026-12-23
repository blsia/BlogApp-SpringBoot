package com.example.Blog.category.internal.service.impl;

import com.example.Blog.category.api.CategoryLookup;
import com.example.Blog.category.api.dto.CategoryView;
import com.example.Blog.category.internal.domain.entity.Category;
import com.example.Blog.category.internal.mapper.CategoryMapper;
import com.example.Blog.category.internal.repository.CategoryRepository;
import com.example.Blog.common.api.PostUsagePort;
import com.example.Blog.common.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
class CategoryLookupImpl implements CategoryLookup {

    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;
    private final PostUsagePort postUsagePort;

    @Override
    public CategoryView getCategory(UUID id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found by id: " + id));
        CategoryView view = categoryMapper.toView(category);
        return new CategoryView(view.id(), view.name(), postUsagePort.countPublishedByCategoryId(id));
    }
}
