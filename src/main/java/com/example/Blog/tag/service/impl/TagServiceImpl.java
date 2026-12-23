package com.example.Blog.tag.service.impl;

import com.example.Blog.tag.domain.entity.Tag;
import com.example.Blog.tag.service.TagService;
import com.example.Blog.tag.repository.TagRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
class TagServiceImpl implements TagService {

    private final TagRepository tagRepository;

    @Override
    public List<Tag> getTags() {
        return List.of();
    }
}
