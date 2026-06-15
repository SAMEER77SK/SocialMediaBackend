package com.example.social.media.service;

import com.example.social.media.request.LikeRequest;
import com.example.social.media.response.FriendResponse;
import com.example.social.media.response.LikeResponse;
import org.springframework.http.ResponseEntity;

public interface LikeService {
    ResponseEntity<LikeResponse> likeOperations(LikeRequest request);
}
