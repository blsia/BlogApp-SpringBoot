package com.example.Blog.tag.mapper;

import com.example.Blog.post.domain.entity.Post;
import com.example.Blog.tag.domain.entity.Tag;
import com.example.Blog.post.domain.enums.PostStatus;
import com.example.Blog.tag.domain.dto.TagResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.ReportingPolicy;

import java.util.Set;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface TagMapper {
    @Mapping(target = "postCount", source = "posts", qualifiedByName = "calculatePostCount")
    TagResponse toTagResponse(Tag tag);

    @Named("calculatePostCount")
    default Integer calculatePostCount(Set<Post> posts) {
        if (posts == null) {
            return 0;
        }
        return (int) posts.stream().
                filter(post -> PostStatus.PUBLISHED.equals(post.getStatus()))
                .count();
    }
}
