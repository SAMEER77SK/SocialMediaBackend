package com.example.social.media.factories.likes;

import com.example.social.media.request.LikeRequest;
import com.example.social.media.response.LikeResponse;
import com.example.social.media.util.RequestType;

public interface LikeOperation {
    RequestType getRequestType();
    LikeResponse perform(LikeRequest request);
}
