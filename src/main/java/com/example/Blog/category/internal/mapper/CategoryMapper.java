package com.example.Blog.category.internal.mapper;

import com.example.Blog.category.api.dto.CategoryView;
import com.example.Blog.category.internal.domain.entity.Category;
import com.example.Blog.category.internal.dto.CategoryResponse;
import com.example.Blog.category.internal.dto.CreateCategoryRequest;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface CategoryMapper {

    @Mapping(target = "postCount", ignore = true)
    CategoryResponse toResponse(Category category);

    @Mapping(target = "postCount", ignore = true)
    CategoryView toView(Category category);

    default Category toEntity(CreateCategoryRequest request) {
        return Category.builder().name(request.getName()).build();
    }
}
