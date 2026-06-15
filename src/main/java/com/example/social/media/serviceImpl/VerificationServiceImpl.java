package com.example.social.media.serviceImpl;

import com.example.social.media.model.User;
import com.example.social.media.repository.UserRepository;
import com.example.social.media.request.CheckOtpRequest;
import com.example.social.media.service.VerificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class VerificationServiceImpl implements VerificationService {
    private final OtpService otpService;
    private final EmailService emailService;
    private final UserRepository userRepository;
    @Override
    public ResponseEntity<String> sendOtp(CheckOtpRequest checkOtpRequest) {
        String otp = otpService.generateOtp(checkOtpRequest.getEmail());
        log.info("Generated OTP for email: {}", checkOtpRequest.getEmail());
        emailService.sendMail(checkOtpRequest.getEmail(), "Your OTP Code", "Your OTP is: " + otp);
        log.info("OTP sent to email: {}", checkOtpRequest.getEmail());
        return ResponseEntity.ok("OTP sent to your email/phone.");
    }

    @Override
    public ResponseEntity<String> verifyOtp(CheckOtpRequest request) {
        log.info("Verifying OTP for email: {}", request.getEmail());
        boolean valid = otpService.validateOtp(request.getEmail(), request.getOtp());
        if (valid) {
            log.info("OTP is valid for email: {}", request.getEmail());
            User user = userRepository.findByEmail(request.getEmail()).orElseThrow(() -> {
                log.error("User not found for email: {}", request.getEmail());
                return new RuntimeException("User not found");
            });
            user.setIsVerified(true);
            userRepository.save(user);
            log.info("User account verified for email: {}", request.getEmail());
            return ResponseEntity.ok("Account verified successfully.");
        } else {
            log.warn("Invalid or expired OTP for email: {}", request.getEmail());
            return ResponseEntity.status(400).body("Invalid or expired OTP.");
        }
    }
}
