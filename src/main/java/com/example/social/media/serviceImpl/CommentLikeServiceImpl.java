package com.example.social.media.serviceImpl;

import com.example.social.media.factories.commentLike.CommentLikeFactory;
import com.example.social.media.request.CommentLikeRequest;
import com.example.social.media.response.CommentLikeResponse;
import com.example.social.media.service.CommentLikeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CommentLikeServiceImpl implements CommentLikeService {
    private final CommentLikeFactory factory;

    @Override
    public ResponseEntity<CommentLikeResponse> commentOperations(CommentLikeRequest request) {
        CommentLikeResponse response = factory.getCommentLikeOperation(request.getRequestType())
                .perform(request);
        return ResponseEntity.ok(response);
    }
}
