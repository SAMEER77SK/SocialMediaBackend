package com.example.social.media.factories.user;

import com.example.social.media.authentication.JwtUtil;
import com.example.social.media.model.User;
import com.example.social.media.repository.UserRepository;
import com.example.social.media.request.UserRequest;
import com.example.social.media.response.UserResponse;
import com.example.social.media.util.RequestType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class ForgotPassword implements UserOperation {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    @Override
    public RequestType getRequestType() {
        return RequestType.FORGOT_PASSWORD;
    }

    @Override
    public UserResponse perform(UserRequest request) {
        log.info("Performing forgot password operation for user: {}", request.getEmail());
        // Implementation for forgot password logic goes here
        User user = userRepository.findByEmail(request.getEmail()).orElseThrow(() -> {
            log.error("User not found with email: {}", request.getEmail());
            return new RuntimeException("User not found with email: " + request.getEmail());
        });

        user.setPasswordHash(passwordEncoder.encode(request.getPasswordHash()));

        userRepository.save(user);
        log.info("Password updated successfully for user: {}", request.getEmail());
        return UserResponse.builder()
                .message("Password updated successfully")
                .build();
    }

}
