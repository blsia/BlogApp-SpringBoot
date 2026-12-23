package com.example.Blog.security.service;

import com.example.Blog.security.domain.entity.User;

import java.util.UUID;

public interface UserService {
    User getUserById(UUID id);
}
