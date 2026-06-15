package com.example.social.media.serviceImpl;

import com.example.social.media.factories.comment.CommentFactory;
import com.example.social.media.request.CommentRequest;
import com.example.social.media.response.CommentResponse;
import com.example.social.media.response.UserResponse;
import com.example.social.media.service.CommentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CommentServiceImpl implements CommentService {
    private final CommentFactory commentFactory;
    @Override
    public ResponseEntity<CommentResponse> commentOperations(CommentRequest request) {
        CommentResponse commentResponse = commentFactory.getCommentOperation(request.getRequestType()).perform(request);
        return ResponseEntity.ok(commentResponse);
    }
}
