package com.example.social.media.response;

public record PostCountResponse(
        Long likeCount,
        Long commentCount,
        Boolean isLiked
) {}
