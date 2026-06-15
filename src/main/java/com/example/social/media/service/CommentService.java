package com.example.social.media.service;

import com.example.social.media.request.CommentRequest;
import com.example.social.media.response.CommentResponse;
import org.springframework.http.ResponseEntity;

public interface CommentService {
    ResponseEntity<CommentResponse> commentOperations(CommentRequest request);
}
