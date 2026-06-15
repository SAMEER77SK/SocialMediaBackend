package com.example.social.media.util;

import lombok.Data;

@Data
public class UserRecommendation {
    private Long user_id;
    private String Bio;
    private double Similarity;
}

