package com.example.social.media.factories.friend;

import com.example.social.media.request.FriendRequest;
import com.example.social.media.response.FriendResponse;
import com.example.social.media.util.RequestType;

public interface FriendOperation {
    RequestType getRequestType();
    FriendResponse perform(FriendRequest request);
}
