package com.example.Blog.tag.internal.service;

import com.example.Blog.tag.internal.dto.TagResponse;

import java.util.List;
import java.util.Set;
import java.util.UUID;

public interface TagService {
    List<TagResponse> getTags();
    List<TagResponse> createTags(Set<String> tagNames);
    void deleteTag(UUID id);
}
