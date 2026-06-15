package com.example.social.media.factories.groupMember;

import com.example.social.media.authentication.JwtUtil;
import com.example.social.media.mapper.GroupMemberMapper;
import com.example.social.media.model.Group;
import com.example.social.media.model.GroupMember;
import com.example.social.media.model.User;
import com.example.social.media.repository.GroupMemberRepository;
import com.example.social.media.request.GroupMemberRequest;
import com.example.social.media.response.GroupMemberResponse;
import com.example.social.media.util.RequestType;
import com.example.social.media.validations.Validations;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LeaveGroup implements GroupMemberOperation{

    private final JwtUtil jwtUtil;
    private final Validations validations;
    private final GroupMemberMapper groupMemberMapper;
    private final GroupMemberRepository groupMemberRepository;

    @Override
    public RequestType getRequestType() {
        return RequestType.LEAVE_GROUP;
    }

    @Override
    public GroupMemberResponse perform(GroupMemberRequest groupMemberRequest) {

        User currentUser = jwtUtil.getCurrentUser();
        Group group = validations.getGroupById(groupMemberRequest.getGroupId());

        GroupMember leaver = groupMemberRepository.findByGroupIdAndUserId(group.getId(), currentUser.getId())
                .orElseThrow(() -> new RuntimeException("You are Not A Member Of this Group"));

        groupMemberRepository.delete(leaver);
       return groupMemberMapper.toLeaveResponse
               (currentUser.getId(), currentUser.getUserName(), group.getName());

    }
}
