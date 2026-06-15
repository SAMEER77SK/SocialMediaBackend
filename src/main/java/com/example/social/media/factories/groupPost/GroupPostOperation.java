package com.example.social.media.factories.groupPost;

import com.example.social.media.request.GroupPostRequest;
import com.example.social.media.response.GroupPostResponse;
import com.example.social.media.util.RequestType;

public interface GroupPostOperation {
    RequestType getRequestType();
GroupPostResponse perform(GroupPostRequest groupPostRequest);

}
