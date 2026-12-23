package com.example.Blog.post.api.dto;

import com.example.Blog.category.api.dto.CategoryView;
import com.example.Blog.post.api.enums.PostStatus;
import com.example.Blog.tag.api.dto.TagView;
import com.example.Blog.user.api.dto.UserView;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.UUID;

public record PostResponse(
        UUID id,
        String title,
        String content,
        UserView author,
        CategoryView category,
        Set<TagView> tags,
        Integer readingTime,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        PostStatus status
) {
}
