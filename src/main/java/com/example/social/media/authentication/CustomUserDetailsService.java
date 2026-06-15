package com.example.social.media.authentication;

import com.example.social.media.model.User;
import com.example.social.media.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {
    private final UserRepository repository;

    @Override
    public UserDetails loadUserByUsername(String identifier) throws UsernameNotFoundException {
        Optional<User> user = repository.findByEmail(identifier);

        if (user.isEmpty()) {
            user = repository.findByUserName(identifier);
        }
        if (user.isEmpty()) {
            user = repository.findByPhoneNumber(identifier);
        }
        if (user.isEmpty()) {
            throw new UsernameNotFoundException("User not found with identifier: " + identifier);
        }

        return new CustomUserDetails(user.get(), identifier);
    }

}