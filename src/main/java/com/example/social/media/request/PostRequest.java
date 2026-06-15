package com.example.social.media.request;

import com.example.social.media.util.RequestType;
import com.example.social.media.util.Visibility;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PostRequest {
    private Long id; //to fetch, update or delete a specific post

    private Long userId; //to fetch posts of a specific user

    private RequestType requestType;

    private String text;

    private Visibility visibility;

    private List<PostContentRequest> postContents;

    //for pagination
    private PaginationRequest paginationRequest;

    //for Recommending Posts
    private String query;
    private Long topk;
}
