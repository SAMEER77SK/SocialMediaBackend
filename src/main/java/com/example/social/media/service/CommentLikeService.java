package com.example.social.media.service;

import com.example.social.media.request.CommentLikeRequest;
import com.example.social.media.response.CommentLikeResponse;
import org.springframework.http.ResponseEntity;

public interface CommentLikeService {
    ResponseEntity<CommentLikeResponse> commentOperations(CommentLikeRequest request);
}
