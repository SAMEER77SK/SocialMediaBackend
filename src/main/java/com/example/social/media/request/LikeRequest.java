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
public class LikeRequest {
    private Long postId;

    private RequestType requestType;
    private Long id;
    private PaginationRequest paginationRequest;
}

