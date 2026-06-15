package com.example.social.media.request;

import com.example.social.media.util.RequestType;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CommentLikeRequest {
    private RequestType requestType;

    private Long commentId;

    private PaginationRequest paginationRequest;
}
