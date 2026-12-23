package com.example.Blog.post.internal.service.impl;

import com.example.Blog.common.api.PostUsagePort;
import com.example.Blog.post.api.enums.PostStatus;
import com.example.Blog.post.internal.repository.PostRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
class PostUsageAdapter implements PostUsagePort {

    private final PostRepository postRepository;

    @Override
    public boolean existsByCategoryId(UUID categoryId) {
        return postRepository.existsByCategoryId(categoryId);
    }

    @Override
    public long countPublishedByCategoryId(UUID categoryId) {
        return postRepository.countByStatusAndCategoryId(PostStatus.PUBLISHED, categoryId);
    }

    @Override
    public boolean existsByTagId(UUID tagId) {
        return postRepository.existsByTagIdsContaining(tagId);
    }

    @Override
    public long countPublishedByTagId(UUID tagId) {
        return postRepository.countByStatusAndTagId(PostStatus.PUBLISHED, tagId);
    }
}
