package com.example.Blog.security.service.impl;

import com.example.Blog.security.domain.entity.User;
import com.example.Blog.security.repository.UserRepository;
import com.example.Blog.security.service.UserService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    @Override
    public User getUserById(UUID id) {
        return userRepository
                .findById(id)
                .orElseThrow(() -> new EntityNotFoundException("User not found by id: " + id));
    }
}
