package com.example.social.media.request;
import lombok.Data;


@Data
public class CheckOtpRequest {
    private String email;
    private String otp;
}
