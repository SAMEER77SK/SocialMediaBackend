package com.example.social.media.service;

import com.example.social.media.request.CheckOtpRequest;
import org.springframework.http.ResponseEntity;

public interface VerificationService {

    ResponseEntity<String> sendOtp(CheckOtpRequest checkOtpRequest);

    ResponseEntity<String> verifyOtp(CheckOtpRequest request);
}
