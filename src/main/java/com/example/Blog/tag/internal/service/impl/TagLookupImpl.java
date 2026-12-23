package com.example.Blog.tag.internal.service.impl;

import com.example.Blog.common.api.PostUsagePort;
import com.example.Blog.common.exception.ResourceNotFoundException;
import com.example.Blog.tag.api.TagLookup;
import com.example.Blog.tag.api.dto.TagView;
import com.example.Blog.tag.internal.domain.entity.Tag;
import com.example.Blog.tag.internal.mapper.TagMapper;
import com.example.Blog.tag.internal.repository.TagRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
class TagLookupImpl implements TagLookup {

    private final TagRepository tagRepository;
    private final TagMapper tagMapper;
    private final PostUsagePort postUsagePort;

    @Override
    public TagView getTag(UUID id) {
        Tag tag = tagRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tag not found with id: " + id));
        return toView(tag);
    }

    @Override
    public Set<TagView> getTagsByIds(Set<UUID> ids) {
        if (ids == null || ids.isEmpty()) {
            return Set.of();
        }
        return tagRepository.findAllById(ids).stream()
                .map(this::toView)
                .collect(Collectors.toSet());
    }

    private TagView toView(Tag tag) {
        return new TagView(
                tag.getId(),
                tag.getName(),
                (int) postUsagePort.countPublishedByTagId(tag.getId())
        );
    }
}
