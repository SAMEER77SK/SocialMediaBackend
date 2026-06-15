package com.example.social.media.factories.comment;

import com.example.social.media.authentication.JwtUtil;
import com.example.social.media.exceptionalHandling.BadFriendRequestException;
import com.example.social.media.model.Comment;
import com.example.social.media.repository.CommentRepository;
import com.example.social.media.request.CommentRequest;
import com.example.social.media.response.CommentResponse;
import com.example.social.media.util.RequestType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class UpdateComment implements CommentOperation{
    private final CommentRepository commentRepository;

    @Override
    public RequestType getRequestType() {
        return RequestType.UPDATE;
    }

    @Override
    public CommentResponse perform(CommentRequest request) {


        Comment comment = commentRepository.findById(request.getId()).orElseThrow(() -> new RuntimeException("Comment not found, invalid comment id"));
        if (JwtUtil.getCurrentUser().getId().equals(comment.getUser().getId())){
        log.info("Updating comment with id {} and text '{}' to '{}'", request.getId(),comment.getText(),request.getText());
            comment.setText(request.getText());
            commentRepository.save(comment);

        log.info("Comment with id {} updated successfully", request.getId());

            return CommentResponse.builder().message("Comment updated Successfully").build();
    }else {
            log.error("User with id {} attempted to update comment with id {} which they do not own", JwtUtil.getCurrentUser().getId(), request.getId());
            throw new BadFriendRequestException("can not update someone else's comment");
        }
    }
}
