package com.example.social.media.factories.user;

import com.example.social.media.model.User;
import com.example.social.media.repository.UserRepository;
import com.example.social.media.request.UserRequest;
import com.example.social.media.response.UserResponse;
import com.example.social.media.util.RequestType;
import com.github.benmanes.caffeine.cache.Cache;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class ValidateOtp implements UserOperation {
    private final Cache<String, String> otpCache;
    private final UserRepository userRepository;

    @Override
    public RequestType getRequestType() {
        return RequestType.VALIDATE_OTP;
    }

    @Override
    public UserResponse perform(UserRequest request) {
        log.info("Validating OTP for user: {}", request.getEmail());
        // Implementation for OTP validation logic goes here

        User user = userRepository.findByEmail(request.getEmail()).orElseThrow(() -> {
            log.error("User not found with email: {}", request.getEmail());
            return new RuntimeException("User not found with email: " + request.getEmail());
        });
        log.info("User found with email: {}", request.getEmail());

        String cachedOtp = otpCache.getIfPresent(request.getEmail());
        if (cachedOtp != null && cachedOtp.equals(request.getOtp())) {
            otpCache.invalidate(request.getEmail());
            log.info("OTP validated successfully for user: {}", request.getEmail());
            return  UserResponse.builder()
                    .message("OTP validated successfully")
                    .email(user.getEmail())
                    .build();
        }
        else {
            log.error("Invalid OTP for user: {}", request.getEmail());
            throw new RuntimeException("Invalid OTP");
        }
    }

}
