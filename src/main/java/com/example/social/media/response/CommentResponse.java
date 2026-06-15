package com.example.social.media.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CommentResponse {
    private Long id;
    private Long userId;
    private String userName;
    private String profilePictureUrl;
    private Long postId;
    private String text;
    private LocalDateTime createdAt;
    private CommentResponse parentComment;
    private Long likeCount;
    private Long replyCount;
    private Boolean likedByCurrentUser;
    private String timeAgo;
    private String message;

    private List<CommentResponse> comments;//for getAll

    //for pagination
    private Integer pageNumber;
    private Integer pageSize;
    private Long totalElements;
    private Integer totalPages;
}
