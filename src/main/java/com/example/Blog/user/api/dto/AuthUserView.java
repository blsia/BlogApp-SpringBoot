package com.example.Blog.user.api.dto;

import java.util.UUID;

public record AuthUserView(UUID id, String email, String password, String name) {
}
