package com.example.social.media.response;

import com.example.social.media.util.UserRecommendation;
import lombok.Data;
import java.util.List;

@Data
public class RecommendationResponse {
    private String query;
    private int top_k;
    private List<UserRecommendation> userRecommendations;
}

