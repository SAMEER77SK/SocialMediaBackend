package com.example.social.media.factories.groupMember;


import com.example.social.media.authentication.JwtUtil;
import com.example.social.media.mapper.GroupMemberMapper;
import com.example.social.media.model.Group;
import com.example.social.media.model.GroupMember;
import com.example.social.media.repository.GroupMemberRepository;
import com.example.social.media.repository.GroupRepository;
import com.example.social.media.request.GroupMemberRequest;
import com.example.social.media.response.GroupMemberResponse;
import com.example.social.media.util.RequestType;
import com.example.social.media.validations.Validations;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class FetchAllGroupMember implements GroupMemberOperation {

    private final JwtUtil jwtUtil;
    private final GroupRepository groupRepository;
    private final GroupMemberRepository groupMemberRepository;
    private final Validations validations;
    private final GroupMemberMapper groupMemberMapper;

    @Override
    public RequestType getRequestType() {
        return RequestType.FETCH_ALL_GROUP_MEMBERS;

    }

    @Override
    public GroupMemberResponse perform(GroupMemberRequest groupMemberRequest) {
        log.info("Fetching members for group ID: {}", groupMemberRequest.getGroupId());

        Group group = validations.getGroupById(groupMemberRequest.getGroupId());

        List<GroupMember> members = groupMemberRepository.findByGroupId(group.getId());

        List<GroupMemberResponse> memberResponseList = groupMemberMapper.toGroupMemberResponseList(members);

        return GroupMemberResponse.builder()
                .members(members.stream().count())
                .allGroupMembers(memberResponseList)
                .build();
    }
}
