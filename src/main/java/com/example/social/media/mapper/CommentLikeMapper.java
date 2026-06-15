package com.example.social.media.mapper;

import com.example.social.media.authentication.JwtUtil;
import com.example.social.media.model.CommentLike;
import com.example.social.media.request.CommentLikeRequest;
import com.example.social.media.response.CommentLikeResponse;
import com.example.social.media.util.DateTimeFormatterUtil;
import com.example.social.media.validations.Validations;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CommentLikeMapper {
    private final Validations validations;

    public CommentLike convertToEntity(CommentLikeRequest request) {
        return CommentLike.builder()
                .comment(validations.getCommentFromDataBase(request.getCommentId()))
                .user(JwtUtil.getCurrentUser())
                .build();
    }

    public CommentLikeResponse convertToResponse(CommentLike commentLike) {
        return CommentLikeResponse.builder()
                .id(commentLike.getId())
                .commentId(commentLike.getComment().getId())
                .userId(commentLike.getUser().getId())
                .firstName(commentLike.getUser().getFirstName())
                .lastName(commentLike.getUser().getLastName())
                .username(commentLike.getUser().getUserName())
                .profilePicUrl(commentLike.getUser().getProfilePicUrl())
                .likedAt(DateTimeFormatterUtil.formatForFrontend(commentLike.getLikedAt()))
                .build();

    }
}
