package com.example.Blog.user.internal.config;

import com.example.Blog.user.internal.domain.entity.User;
import com.example.Blog.user.internal.repository.UserRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
class SampleUserBootstrap {

    private static final String EMAIL = "user@Test.com";
    private static final String PASSWORD = "password";

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @PostConstruct
    void init() {
        userRepository.findByEmail(EMAIL).orElseGet(() -> userRepository.save(User.builder()
                .name("Test user")
                .email(EMAIL)
                .password(passwordEncoder.encode(PASSWORD))
                .build()));
    }
}
