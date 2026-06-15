package com.example.social.media.factories.commentLike;

import com.example.social.media.request.CommentLikeRequest;
import com.example.social.media.response.CommentLikeResponse;
import com.example.social.media.util.RequestType;

public interface CommentLikeOperation {
    RequestType getRequestType();
    CommentLikeResponse perform(CommentLikeRequest request);
}
