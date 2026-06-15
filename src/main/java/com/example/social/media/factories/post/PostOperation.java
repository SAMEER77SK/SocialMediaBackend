package com.example.social.media.factories.post;

import com.example.social.media.request.PostRequest;
import com.example.social.media.response.PostResponse;
import com.example.social.media.util.RequestType;

public interface PostOperation {
    RequestType getRequestType();
    PostResponse perform(PostRequest request);
}

