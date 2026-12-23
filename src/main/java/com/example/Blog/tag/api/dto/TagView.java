package com.example.Blog.tag.api.dto;

import java.util.UUID;

public record TagView(UUID id, String name, Integer postCount) {
}
