package com.example.Blog.post.domain.dto;

import com.example.Blog.category.domain.dto.CategoryDto;
import com.example.Blog.post.domain.enums.PostStatus;
import com.example.Blog.security.domain.dto.AuthorDto;
import com.example.Blog.tag.domain.dto.TagDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PostDto {
    private UUID id;
    private String title;
    private String content;
    private AuthorDto author;
    private CategoryDto category;
    private Set<TagDto> tags;
    private Integer readingTime;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private PostStatus status;
}
