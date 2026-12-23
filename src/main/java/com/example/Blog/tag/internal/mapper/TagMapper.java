package com.example.Blog.tag.internal.mapper;

import com.example.Blog.tag.internal.domain.entity.Tag;
import com.example.Blog.tag.internal.dto.TagResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface TagMapper {

    @Mapping(target = "postCount", ignore = true)
    TagResponse toResponse(Tag tag);
}
