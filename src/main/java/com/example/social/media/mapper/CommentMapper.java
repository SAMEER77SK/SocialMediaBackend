package com.example.social.media.mapper;

import com.example.social.media.authentication.JwtUtil;
import com.example.social.media.model.Comment;
import com.example.social.media.response.CommentResponse;
import com.example.social.media.util.DateTimeFormatterUtil;
import com.example.social.media.validations.Validations;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CommentMapper {
    private final Validations validations;

    public CommentResponse convert(Comment comment){
        CommentResponse commentResponse = CommentResponse.builder()
                .id(comment.getId())
                .text(comment.getText())
                .postId(comment.getPost().getId())
                .userId(comment.getUser().getId())
                .userName(comment.getUser().getUserName())
                .profilePictureUrl(comment.getUser().getProfilePicUrl())
                .likeCount( validations.countCommentLikes(comment.getId()))
                .replyCount(validations.countReplies(comment.getId()))
                .likedByCurrentUser(validations.isCommentLikedByUser(comment.getId(), JwtUtil.getCurrentUserId()))
                .timeAgo(DateTimeFormatterUtil.formatForFrontend(comment.getCreatedAt()))
                .build();
        if(comment.getParentComment() != null) {
            commentResponse.setParentComment(convert(comment.getParentComment()));
//            commentResponse.setReplyCount(null); // To avoid redundancy in replies
        }
        return commentResponse;
    }
}
