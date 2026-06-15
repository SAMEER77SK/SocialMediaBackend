package com.example.social.media.request;

import com.example.social.media.util.RequestType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CommentRequest {
    private Long post;
    private String text;
    private Long parentId;//for replies

    private RequestType requestType;//for factories
    private Long id;

    private PaginationRequest paginationRequest;
}
