package com.example.Blog.post.service.impl;

import com.example.Blog.category.domain.entity.Category;
import com.example.Blog.category.service.CategoryService;
import com.example.Blog.post.domain.dto.CreatePostRequestDto;
import com.example.Blog.post.domain.entity.Post;
import com.example.Blog.post.domain.enums.PostStatus;
import com.example.Blog.post.repository.PostRepository;
import com.example.Blog.post.service.PostService;
import com.example.Blog.security.domain.entity.User;
import com.example.Blog.tag.domain.entity.Tag;
import com.example.Blog.tag.service.TagService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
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
    private final CategoryService categoryService;
    private final TagService tagService;

    @Override
    @Transactional(readOnly = true)
    public List<Post> getAllPosts(UUID categoryId, UUID tagId) {
        if (categoryId != null && tagId != null) {
            Category category = categoryService.getCategoryById(categoryId);
            Tag tag = tagService.getTagById(tagId);
            return postRepository.findAllByStatusAndCategoryAndTagsContaining(
                    PostStatus.PUBLISHED,
                    category,
                    tag
            );
        }

        if (categoryId != null) {
            Category category = categoryService.getCategoryById(categoryId);
            return postRepository.findAllByStatusAndCategory(
                    PostStatus.PUBLISHED,
                    category
            );
        }

        if (tagId != null) {
            Tag tag = tagService.getTagById(tagId);
            return postRepository.findAllByStatusAndTagsContaining(
                    PostStatus.PUBLISHED,
                    tag
            );
        }

        return postRepository.findAllByStatus(PostStatus.PUBLISHED);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Post> getDraftPosts(User user) {
        return postRepository.findAllByAuthorAndStatus(user, PostStatus.DRAFT);
    }

    @Override
    @Transactional
    public Post createPost(User user, CreatePostRequestDto createPostRequest) {
        Post newPost = new Post();
        applyRequest(newPost, createPostRequest);
        newPost.setAuthor(user);
        return postRepository.save(newPost);
    }

    @Override
    @Transactional
    public Post updatePost(UUID id, User user, CreatePostRequestDto createPostRequest) {
        Post post = getPostById(id);
        checkAuthor(post, user);
        applyRequest(post, createPostRequest);
        return postRepository.save(post);
    }

    @Override
    @Transactional
    public void deletePost(UUID id, User user) {
        Post post = getPostById(id);
        checkAuthor(post, user);
        postRepository.delete(post);
    }

    private Post getPostById(UUID id) {
        return postRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Post not found with id: " + id));
    }

    private void checkAuthor(Post post, User user) {
        if (!post.getAuthor().getId().equals(user.getId())) {
            throw new AccessDeniedException("You are not the author of this post");
        }
    }

    private void applyRequest(Post post, CreatePostRequestDto createPostRequest) {
        post.setTitle(createPostRequest.getTitle());
        post.setContent(createPostRequest.getContent());
        post.setStatus(createPostRequest.getStatus());
        post.setReadingTime(calculateReadingTime(createPostRequest.getContent()));

        Category category = categoryService.getCategoryById(createPostRequest.getCategoryId());
        post.setCategory(category);

        Set<UUID> tagIds = createPostRequest.getTagIds();
        List<Tag> tags = tagIds == null ? List.of() : tagService.getTagByIds(tagIds);
        post.setTags(new HashSet<>(tags));
    }

    private Integer calculateReadingTime(String content) {
        if (content == null || content.isBlank()) {
            return 0;
        }
        int wordCount = content.trim().split("\\s+").length;
        return Math.max(1, (int) Math.ceil(wordCount / 200.0));
    }
}
