package com.example.social.media.request;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RecommendationRequest {

    private String query;
    private Long top_k;
    
}
