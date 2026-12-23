package com.example.Blog.post.internal.service.impl;

import com.example.Blog.category.api.CategoryLookup;
import com.example.Blog.common.exception.ForbiddenActionException;
import com.example.Blog.common.exception.ResourceNotFoundException;
import com.example.Blog.post.api.dto.CreatePostRequest;
import com.example.Blog.post.api.dto.PostResponse;
import com.example.Blog.post.api.enums.PostStatus;
import com.example.Blog.post.internal.domain.entity.Post;
import com.example.Blog.post.internal.mapper.PostMapper;
import com.example.Blog.post.internal.repository.PostRepository;
import com.example.Blog.post.internal.service.PostService;
import com.example.Blog.tag.api.TagLookup;
import com.example.Blog.user.api.UserLookup;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
class PostServiceImpl implements PostService {

    private final PostRepository postRepository;
    private final PostMapper postMapper;
    private final UserLookup userLookup;
    private final CategoryLookup categoryLookup;
    private final TagLookup tagLookup;

    @Override
    @Transactional(readOnly = true)
    public List<PostResponse> getAllPosts(UUID categoryId, UUID tagId) {
        List<Post> posts;
        if (categoryId != null && tagId != null) {
            categoryLookup.getCategory(categoryId);
            tagLookup.getTag(tagId);
            posts = postRepository.findAllByStatusAndCategoryIdAndTagId(
                    PostStatus.PUBLISHED, categoryId, tagId);
        } else if (categoryId != null) {
            categoryLookup.getCategory(categoryId);
            posts = postRepository.findAllByStatusAndCategoryId(PostStatus.PUBLISHED, categoryId);
        } else if (tagId != null) {
            tagLookup.getTag(tagId);
            posts = postRepository.findAllByStatusAndTagId(PostStatus.PUBLISHED, tagId);
        } else {
            posts = postRepository.findAllByStatus(PostStatus.PUBLISHED);
        }
        return posts.stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<PostResponse> getDraftPosts(UUID userId) {
        userLookup.getUserById(userId);
        return postRepository.findAllByAuthorIdAndStatus(userId, PostStatus.DRAFT).stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public PostResponse createPost(UUID userId, CreatePostRequest request) {
        userLookup.getUserById(userId);
        categoryLookup.getCategory(request.getCategoryId());
        tagLookup.getTagsByIds(request.getTagIds());

        Post newPost = new Post();
        applyRequest(newPost, request);
        newPost.setAuthorId(userId);
        return toResponse(postRepository.save(newPost));
    }

    @Override
    @Transactional
    public PostResponse updatePost(UUID id, UUID userId, CreatePostRequest request) {
        Post post = getPostById(id);
        checkAuthor(post, userId);
        categoryLookup.getCategory(request.getCategoryId());
        tagLookup.getTagsByIds(request.getTagIds());

        applyRequest(post, request);
        return toResponse(postRepository.save(post));
    }

    @Override
    @Transactional
    public void deletePost(UUID id, UUID userId) {
        Post post = getPostById(id);
        checkAuthor(post, userId);
        postRepository.delete(post);
    }

    private Post getPostById(UUID id) {
        return postRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Post not found with id: " + id));
    }

    private void checkAuthor(Post post, UUID userId) {
        if (!post.getAuthorId().equals(userId)) {
            throw new ForbiddenActionException("You are not the author of this post");
        }
    }

    private void applyRequest(Post post, CreatePostRequest request) {
        post.setTitle(request.getTitle());
        post.setContent(request.getContent());
        post.setStatus(request.getStatus());
        post.setReadingTime(calculateReadingTime(request.getContent()));
        post.setCategoryId(request.getCategoryId());
        post.setTagIds(request.getTagIds() == null ? new HashSet<>() : new HashSet<>(request.getTagIds()));
    }

    private PostResponse toResponse(Post post) {
        PostResponse response = postMapper.toResponse(post);
        return new PostResponse(
                response.id(),
                response.title(),
                response.content(),
                userLookup.getUserById(post.getAuthorId()),
                categoryLookup.getCategory(post.getCategoryId()),
                tagLookup.getTagsByIds(post.getTagIds()),
                response.readingTime(),
                response.createdAt(),
                response.updatedAt(),
                response.status()
        );
    }

    private Integer calculateReadingTime(String content) {
        if (content == null || content.isBlank()) {
            return 0;
        }
        int wordCount = content.trim().split("\\s+").length;
        return Math.max(1, (int) Math.ceil(wordCount / 200.0));
    }
}
