package com.example.Blog.category.api.dto;

import java.util.UUID;

public record CategoryView(UUID id, String name, long postCount) {
}
