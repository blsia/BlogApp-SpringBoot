package com.example.Blog.post.mapper;

import com.example.Blog.category.mapper.CategoryMapper;
import com.example.Blog.post.domain.dto.PostDto;
import com.example.Blog.post.domain.entity.Post;
import com.example.Blog.tag.mapper.TagMapper;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        uses = {CategoryMapper.class, TagMapper.class}
)
public interface PostMapper {

    PostDto toDto(Post post);
}
