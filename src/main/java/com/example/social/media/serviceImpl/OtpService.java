package com.example.social.media.serviceImpl;

import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class OtpService {
    private final Map<String, String> otpStorage = new ConcurrentHashMap<>();
    private final Map<String, Long> expiryStorage = new ConcurrentHashMap<>();

    public String generateOtp(String identifier) {
        String otp = String.valueOf((int) (Math.random() * 900000) + 100000);
        otpStorage.put(identifier, otp);
        expiryStorage.put(identifier, System.currentTimeMillis() + 5 * 60 * 1000);
        return otp;
    }


    public boolean validateOtp(String identifier, String otp) {
        if (!otpStorage.containsKey(identifier)) return false;
        if (System.currentTimeMillis() > expiryStorage.get(identifier)) {
            otpStorage.remove(identifier);
            expiryStorage.remove(identifier);
            return false;
        }
        boolean valid = otp.equals(otpStorage.get(identifier));
        if (valid) {
            otpStorage.remove(identifier);
            expiryStorage.remove(identifier);
        }
        return valid;
    }
}

