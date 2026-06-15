package com.example.social.media.response;

import com.example.social.media.util.Visibility;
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
public class PostResponse {
    //for pagination
    private Integer pageNumber;
    private Integer pageSize;
    private Long totalElements;
    private Integer totalPages;

    private Long id;
    private Long user;
    private String firstName;
    private String lastName;
    private String username;
    private String profilePicture;
    private String text;
    private LocalDateTime createdAt;
    private Visibility visibility;
    private String timeStamp;

    private List<PostContentResponse> postContents;//for get all

    private String postContent;//for create post

    private Boolean isLiked;//to know whether the post is liked by current user or not

    private Long comments;//no of comments
    private Long likes;//no of likes


    private List<PostResponse> posts;//this is to get List of posts
    private String message;//to send success or error message

}
