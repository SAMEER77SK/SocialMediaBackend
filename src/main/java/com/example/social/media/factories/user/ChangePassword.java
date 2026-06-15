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
public class ChangePassword implements UserOperation {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public RequestType getRequestType() {
        return RequestType.CHANGE_PASSWORD;
    }

    @Override
    public UserResponse perform(UserRequest request) {
        log.info("Performing change password operation for user: {}", request.getEmail());
        // Implementation for change password logic goes here
        User currentUser = JwtUtil.getCurrentUser();

        boolean matches = passwordEncoder.matches( request.getOldPassword(),currentUser.getPasswordHash());

        if (matches==false){
            log.error("Old password is incorrect for user: {}", request.getEmail());
                throw new RuntimeException("Old password is incorrect");
            }
        else {
            if (request.getNewPassword().equals(request.getOldPassword())) {
                log.error("New password cannot be the same as old password for user: {}", request.getEmail());
                throw new RuntimeException("New password cannot be the same as old password");
            }else {
                currentUser.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
                userRepository.save(currentUser);
                log.info("Password changed successfully for user: {}", request.getEmail());
                return UserResponse.builder()
                        .message("Password changed successfully")
                        .build();
            }
        }

    }
}
