package com.example.social.media.controller;

import com.example.social.media.request.CheckOtpRequest;
import com.example.social.media.service.VerificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/verification")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class VerificationController {
    private final VerificationService verificationService;

    @PostMapping("/sendOtp")
    public ResponseEntity<String> sendOtp(@RequestBody CheckOtpRequest checkOtpRequest) {
       return verificationService.sendOtp(checkOtpRequest);
    }

    @PostMapping("/verify")
    public ResponseEntity<String> verifyOtp(@RequestBody CheckOtpRequest request) {
        return verificationService.verifyOtp(request);
    }
}

