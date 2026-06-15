package com.example.social.media.serviceImpl;

import com.example.social.media.factories.likes.LikeFactory;
import com.example.social.media.request.LikeRequest;
import com.example.social.media.response.LikeResponse;
import com.example.social.media.service.LikeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class LikeServiceImpl implements LikeService {
    private final LikeFactory likeFactory;
    @Override
    public ResponseEntity<LikeResponse> likeOperations(LikeRequest request) {
        LikeResponse likeResponse = likeFactory.getLikeOperation(request.getRequestType()).perform(request);
        return ResponseEntity.ok(likeResponse);
    }
}
