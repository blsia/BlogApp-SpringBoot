package com.example.Blog.post.internal.service;

import com.example.Blog.post.api.dto.CreatePostRequest;
import com.example.Blog.post.api.dto.PostResponse;

import java.util.List;
import java.util.UUID;

public interface PostService {
    List<PostResponse> getAllPosts(UUID categoryId, UUID tagId);
    List<PostResponse> getDraftPosts(UUID userId);
    PostResponse createPost(UUID userId, CreatePostRequest request);
    PostResponse updatePost(UUID id, UUID userId, CreatePostRequest request);
    void deletePost(UUID id, UUID userId);
}
