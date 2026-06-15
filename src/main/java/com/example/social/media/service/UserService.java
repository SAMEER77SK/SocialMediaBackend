package com.example.social.media.service;

import com.example.social.media.request.LoginRequest;
import com.example.social.media.request.UserRequest;
import com.example.social.media.response.UserResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;

import java.util.Map;

public interface UserService {

    ResponseEntity<UserResponse> userOperations(UserRequest request);

    ResponseEntity<UserResponse> signUp(UserRequest request);

    ResponseEntity<Map<String, String>> login(LoginRequest request, String ip);

    ResponseEntity<Map<String, String>> refresh(Map<String, String> request);

    ResponseEntity<UserResponse> getLoggedInUser();
}
