package com.example.social.media.factories.user;

import com.example.social.media.model.User;
import com.example.social.media.repository.UserRepository;
import com.example.social.media.request.UserRequest;
import com.example.social.media.response.UserResponse;
import com.example.social.media.serviceImpl.EmailService;
import com.example.social.media.util.RequestType;
import com.github.benmanes.caffeine.cache.Cache;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Random;

@Service
@RequiredArgsConstructor
@Slf4j
public class GenerateOtp implements UserOperation {
    private final UserRepository userRepository;
    private final Cache<String, String> otpCache;
    private final EmailService emailService;

    @Override
    public RequestType getRequestType() {
        return RequestType.GENERATE_OTP;
    }

    @Override
    public UserResponse perform(UserRequest request) {
        log.info("Performing Generate OTP operation for user: {}", request.getEmail());
        // Implementation for forgot password logic goes here
        User user = userRepository.findByEmail(request.getEmail()).orElseThrow(() -> {
            log.error("User not found with email: {}", request.getEmail());
            return new RuntimeException("User not found with email: " + request.getEmail());
        });
        log.info("User found with email: {}", request.getEmail());

        String otp = String.format("%06d", new Random().nextInt(1000000));
        log.info(otp);

        otpCache.put(user.getEmail(), otp);

        emailService.sendMail(user.getEmail(), "Your OTP Code", "Your OTP code is: " + otp);
        log.info("OTP sent to email: {}", user.getEmail());

        return UserResponse.builder()
                .message("OTP sent to email: " + user.getEmail())
                .email(user.getEmail())
                .build();
    }

}
