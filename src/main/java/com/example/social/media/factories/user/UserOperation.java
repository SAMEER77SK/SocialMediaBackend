package com.example.social.media.factories.user;

import com.example.social.media.request.UserRequest;
import com.example.social.media.response.UserResponse;
import com.example.social.media.util.RequestType;

public interface UserOperation {
    RequestType getRequestType();
    UserResponse perform(UserRequest request);
}
