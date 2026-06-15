package com.example.social.media.factories.group;


import com.example.social.media.authentication.JwtUtil;
import com.example.social.media.mapper.GroupMapper;
import com.example.social.media.model.GroupMember;
import com.example.social.media.repository.GroupMemberRepository;
import com.example.social.media.request.GroupRequest;
import com.example.social.media.response.GroupResponse;
import com.example.social.media.util.RequestType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FetchUserGroups implements GroupOperation {
    private final GroupMemberRepository groupMemberRepository;
    private final GroupMapper groupMapper;


    @Override
    public RequestType getRequestType() {
        return RequestType.FETCH_USER_GROUPS;
    }

    @Override
    public GroupResponse perform(GroupRequest groupRequest) {

        Long currentUserId = JwtUtil.getCurrentUser().getId();

        List<GroupMember> memberships = groupMemberRepository.findByUserId(currentUserId);

        List<GroupResponse> allGroups = memberships.stream()
                .map(membership -> groupMapper.toGroupResponse(membership.getGroup()))
                .collect(Collectors.toList());

        return GroupResponse.builder()
                .groupList(allGroups)
                .build();

    }
}

