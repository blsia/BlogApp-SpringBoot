package com.example.Blog.user.internal.service;

import com.example.Blog.common.exception.ResourceNotFoundException;
import com.example.Blog.user.api.UserLookup;
import com.example.Blog.user.api.dto.AuthUserView;
import com.example.Blog.user.api.dto.UserView;
import com.example.Blog.user.internal.domain.entity.User;
import com.example.Blog.user.internal.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
class UserLookupImpl implements UserLookup {

    private final UserRepository userRepository;

    @Override
    public UserView getUserById(UUID id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found by id: " + id));
        return new UserView(user.getId(), user.getName());
    }

    @Override
    public Optional<AuthUserView> findAuthUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .map(user -> new AuthUserView(user.getId(), user.getEmail(), user.getPassword(), user.getName()));
    }
}
