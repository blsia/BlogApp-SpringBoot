package com.example.Blog.post.internal.controller;

import com.example.Blog.post.api.dto.CreatePostRequest;
import com.example.Blog.post.api.dto.PostResponse;
import com.example.Blog.post.internal.service.PostService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping(path = "/api/v1/posts")
@RequiredArgsConstructor
public class PostController {

    private final PostService postService;

    @GetMapping
    public ResponseEntity<List<PostResponse>> getAllPosts(
            @RequestParam(required = false) UUID categoryId,
            @RequestParam(required = false) UUID tagId) {
        return ResponseEntity.ok(postService.getAllPosts(categoryId, tagId));
    }

    @GetMapping(path = "/drafts")
    public ResponseEntity<List<PostResponse>> getDrafts(@RequestAttribute UUID userId) {
        return ResponseEntity.ok(postService.getDraftPosts(userId));
    }

    @PostMapping
    public ResponseEntity<PostResponse> createPost(
            @Valid @RequestBody CreatePostRequest request,
            @RequestAttribute UUID userId) {
        return new ResponseEntity<>(postService.createPost(userId, request), HttpStatus.CREATED);
    }

    @PutMapping(path = "/{id}")
    public ResponseEntity<PostResponse> updatePost(
            @PathVariable UUID id,
            @Valid @RequestBody CreatePostRequest request,
            @RequestAttribute UUID userId) {
        return ResponseEntity.ok(postService.updatePost(id, userId, request));
    }

    @DeleteMapping(path = "/{id}")
    public ResponseEntity<Void> deletePost(
            @PathVariable UUID id,
            @RequestAttribute UUID userId) {
        postService.deletePost(id, userId);
        return ResponseEntity.noContent().build();
    }
}
