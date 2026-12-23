package com.example.Blog.post.service;

import com.example.Blog.post.domain.dto.CreatePostRequestDto;
import com.example.Blog.post.domain.entity.Post;
import com.example.Blog.security.domain.entity.User;

import java.util.List;
import java.util.UUID;

public interface PostService {
    List<Post> getAllPosts(UUID categoryId, UUID tagId);
    List<Post> getDraftPosts(User user);
    Post createPost(User user, CreatePostRequestDto createPostRequest);
    Post updatePost(UUID id, User user, CreatePostRequestDto createPostRequest);
    void deletePost(UUID id, User user);
}
