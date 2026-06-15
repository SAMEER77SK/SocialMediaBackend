package com.example.social.media.factories.group;


import com.example.social.media.mapper.GroupMapper;
import com.example.social.media.model.Group;
import com.example.social.media.request.GroupRequest;
import com.example.social.media.response.GroupResponse;
import com.example.social.media.util.RequestType;
import com.example.social.media.validations.Validations;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class FetchGroup implements GroupOperation {

    private final Validations validations;
    private final GroupMapper groupMapper;

    @Override
    public RequestType getRequestType() {
        return RequestType.FETCH;
    }

    @Override
    public GroupResponse perform(GroupRequest groupRequest) {

        Group group = validations.getGroupById(groupRequest.getGroupId());
        GroupResponse groupResponse = groupMapper.toGroupResponse(group);
        return groupResponse;

    }
}

