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
public class DeleteComment implements CommentOperation{
    private final CommentRepository commentRepository;

    @Override
    public RequestType getRequestType() {
        return RequestType.DELETE;
    }

    @Override
    public CommentResponse perform(CommentRequest request) {

        Comment comment = commentRepository.findById(request.getId()).orElseThrow(() -> new RuntimeException("Comment not found, invalid comment id"));
        if (JwtUtil.getCurrentUserId().equals(comment.getUser().getId())){
            log.info("Deleting comment with id: {} by user id: {}", comment.getId(), JwtUtil.getCurrentUserId());
        commentRepository.delete(comment);
        return CommentResponse.builder().message("Comment deleted successfully").build();
        }else {
            log.warn("User id: {} attempted to delete comment id: {} owned by user id: {}", JwtUtil.getCurrentUserId(), comment.getId(), comment.getUser().getId());
            throw new BadFriendRequestException("can not delete someone else's comment");
        }
    }
}
