package com.example.social.media.factories.groupJoinRequest;


import com.example.social.media.request.GroupJoinRequestDto;
import com.example.social.media.response.GroupJoinRequestResponse;
import com.example.social.media.util.RequestType;

public interface GroupJoinRequestOperation {

    RequestType getRequestType();
    GroupJoinRequestResponse perform(GroupJoinRequestDto groupJoinRequestDto);
}
