package com.example.social.media.factories.comment;

import com.example.social.media.request.CommentRequest;
import com.example.social.media.request.UserRequest;
import com.example.social.media.response.CommentResponse;
import com.example.social.media.response.UserResponse;
import com.example.social.media.util.RequestType;

public interface CommentOperation {
    RequestType getRequestType();
    CommentResponse perform(CommentRequest request);
}
