package com.example.Blog.security.internal.userdetails;

import com.example.Blog.user.api.UserLookup;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
class BlogUserDetailsService implements UserDetailsService {

    private final UserLookup userLookup;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        return userLookup.findAuthUserByEmail(email)
                .map(BlogUserDetails::new)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + email));
    }
}
