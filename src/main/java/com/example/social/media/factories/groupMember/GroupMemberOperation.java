package com.example.social.media.factories.groupMember;


import com.example.social.media.model.GroupMember;
import com.example.social.media.request.GroupMemberRequest;
import com.example.social.media.response.GroupMemberResponse;
import com.example.social.media.util.RequestType;

public interface GroupMemberOperation {
    RequestType getRequestType();
    GroupMemberResponse perform(GroupMemberRequest groupMemberRequest);
}
