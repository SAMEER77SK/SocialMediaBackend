package com.example.social.media.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CommentLikeResponse {
    private Long id;
    private Long commentId;
    private Long userId;
    private String firstName;
    private String lastName;
    private String username;
    private String profilePicUrl;
    private String likedAt;

    private List<CommentLikeResponse> commentLikes;// For fetching multiple comment likes
    private String message;

    //for pagination
    private Integer pageNumber;
    private Integer pageSize;
    private Long totalElements;
    private Integer totalPages;
}
