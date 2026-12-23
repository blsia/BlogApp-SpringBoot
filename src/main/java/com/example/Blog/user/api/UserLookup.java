package com.example.Blog.user.api;

import com.example.Blog.user.api.dto.AuthUserView;
import com.example.Blog.user.api.dto.UserView;

import java.util.Optional;
import java.util.UUID;

/**
 * Kontrak publik modul user. Modul lain hanya boleh bergantung pada interface ini
 * dan DTO view, bukan pada User entity atau UserRepository.
 */
public interface UserLookup {
    UserView getUserById(UUID id);

    Optional<AuthUserView> findAuthUserByEmail(String email);
}
