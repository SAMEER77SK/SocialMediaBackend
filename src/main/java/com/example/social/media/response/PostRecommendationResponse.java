package com.example.social.media.response;

import com.example.social.media.util.PostRecommendation;
import lombok.Data;

import java.util.List;

@Data
public class PostRecommendationResponse {
    private String query;
    private List<PostRecommendation> results;
}
