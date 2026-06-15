package com.example.social.media.controller;

import com.example.social.media.authentication.CustomUserDetails;
import com.example.social.media.authentication.JwtUtil;
import com.example.social.media.model.UserFcmToken;
import com.example.social.media.repository.UserFcmTokenRepository;
import com.example.social.media.request.FcmTokenRequest;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Slf4j
@RequestMapping("/api/fcm")
public class FcmController {
    @Autowired
    private UserFcmTokenRepository fcmTokenRepository;

    @PostMapping("/register")
    public ResponseEntity<String> registerToken(@RequestBody FcmTokenRequest request) {

        Long userId = JwtUtil.getCurrentUserId();

        if (userId == null) {
            return ResponseEntity.status(401).body("Unauthorized");
        }

        String token = request.getToken();

        if (token == null || token.isBlank()) {
            return ResponseEntity.badRequest().body("FCM token is missing!");
        }

        boolean exists = fcmTokenRepository.existsByUserIdAndToken(userId, token);

        if (!exists) {
            UserFcmToken entity = new UserFcmToken();
            entity.setUserId(userId);
            entity.setToken(token);
            fcmTokenRepository.save(entity);
        }

        return ResponseEntity.ok("FCM Token registered successfully");
    }

    @PostMapping("/unregister")
    @Transactional
    public ResponseEntity<String> unregisterToken(@RequestBody FcmTokenRequest fcmTokenRequest){

        Long userId = JwtUtil.getCurrentUserId();
        String token = fcmTokenRequest.getToken();

        fcmTokenRepository.deleteByToken(token);

        return ResponseEntity.ok("FCM token Removed");
    }
}