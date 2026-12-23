package com.example.Blog.tag.internal.service.impl;

import com.example.Blog.common.api.PostUsagePort;
import com.example.Blog.common.exception.ResourceConflictException;
import com.example.Blog.tag.internal.domain.entity.Tag;
import com.example.Blog.tag.internal.dto.TagResponse;
import com.example.Blog.tag.internal.mapper.TagMapper;
import com.example.Blog.tag.internal.repository.TagRepository;
import com.example.Blog.tag.internal.service.TagService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
class TagServiceImpl implements TagService {

    private final TagRepository tagRepository;
    private final TagMapper tagMapper;
    private final PostUsagePort postUsagePort;

    @Override
    public List<TagResponse> getTags() {
        return tagRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    @Override
    public List<TagResponse> createTags(Set<String> tagNames) {
        List<Tag> existingTags = tagRepository.findByNameIn(tagNames);
        Set<String> existingTagNames = existingTags.stream()
                .map(Tag::getName)
                .collect(Collectors.toSet());

        List<Tag> newTags = tagNames.stream()
                .filter(name -> !existingTagNames.contains(name))
                .map(name -> Tag.builder().name(name).build())
                .toList();

        List<Tag> savedTags = new ArrayList<>();
        if (!newTags.isEmpty()) {
            savedTags.addAll(tagRepository.saveAll(newTags));
        }
        savedTags.addAll(existingTags);

        return savedTags.stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    @Override
    public void deleteTag(UUID id) {
        tagRepository.findById(id).ifPresent(tag -> {
            if (postUsagePort.existsByTagId(id)) {
                throw new ResourceConflictException("Cannot delete tag with post");
            }
            tagRepository.deleteById(id);
        });
    }

    private TagResponse toResponse(Tag tag) {
        TagResponse response = tagMapper.toResponse(tag);
        response.setPostCount((int) postUsagePort.countPublishedByTagId(tag.getId()));
        return response;
    }
}
