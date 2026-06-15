package com.example.social.media.factories.group;


import com.example.social.media.request.GroupCreationRequest;
import com.example.social.media.request.GroupRequest;
import com.example.social.media.response.GroupResponse;
import com.example.social.media.util.RequestType;
import org.springframework.stereotype.Component;

@Component

public interface GroupOperation {

    RequestType getRequestType();

    GroupResponse perform(GroupRequest groupRequest);
}

