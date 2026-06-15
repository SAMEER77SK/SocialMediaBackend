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
public class LikeResponse {
    private Long id;
    private Long userId;// ID of the user who liked the post
    private String firstName;// First name of the user who liked the post
    private String lastName;// Last name of the user who liked the post
    private String userName;// Name of the user who liked the post
    private String profilePicUrl;// Profile picture URL of the user who liked the post
    private Long postId;// ID of the post that was liked
    private String likedAt;

    private String message;// Success or error message

    private List<LikeResponse> likes;

    //for pagination
    private Integer pageNumber;
    private Integer pageSize;
    private Long totalElements;
    private Integer totalPages;

}

