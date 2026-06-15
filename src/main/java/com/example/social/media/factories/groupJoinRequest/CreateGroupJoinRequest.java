package com.example.social.media.factories.groupJoinRequest;


import com.example.social.media.authentication.JwtUtil;
import com.example.social.media.mapper.GroupJoinRequestMapper;
import com.example.social.media.mapper.GroupMemberMapper;
import com.example.social.media.model.Group;
import com.example.social.media.model.GroupJoinRequest;
import com.example.social.media.model.GroupMember;
import com.example.social.media.model.User;
import com.example.social.media.repository.GroupJoinRequestRepository;
import com.example.social.media.repository.GroupMemberRepository;
import com.example.social.media.request.GroupJoinRequestDto;
import com.example.social.media.response.GroupJoinRequestResponse;
import com.example.social.media.util.*;
import com.example.social.media.validations.Validations;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class CreateGroupJoinRequest implements GroupJoinRequestOperation {


    private final GroupMemberRepository groupMemberRepository;
    private final GroupJoinRequestRepository groupJoinRequestRepository;
    private final GroupJoinRequestMapper groupJoinRequestMapper;
    private final GroupMemberMapper groupMemberMapper;
    private final Validations validations;

    @Override
    public RequestType getRequestType() {
        return RequestType.JOIN_GROUP;
    }

    @Override
    public GroupJoinRequestResponse perform(GroupJoinRequestDto groupJoinRequestDto) {

        User currentUser = JwtUtil.getCurrentUser();
        log.info("Join request process started by user: {} for group id: {}", currentUser.getId(), groupJoinRequestDto.getGroupId());

        Group group = validations.getGroupById(groupJoinRequestDto.getGroupId());

        if (groupMemberRepository.existsByGroupIdAndUserId
                (groupJoinRequestDto.getGroupId(), currentUser.getId())) {
            log.info("User {} is already a member of group {}. Request aborted.", currentUser.getId(), group.getId());
            throw new RuntimeException("You are already a member of this group!");

        }

        if (group.getJoinPolicy() == JoinPolicy.PUBLIC && group.getGroupType() == GroupType.PUBLIC) {
            log.info("Group {} is PUBLIC. Adding user {} directly as a member.", group.getName(), currentUser.getUserName());
            GroupMember groupMember = groupMemberMapper.toGroupMember(group, currentUser);
            groupMemberRepository.save(groupMember);
            return GroupJoinRequestResponse.builder()
                    .message("Joined Successfully!")
                    .status(Status.ACCEPTED)
                    .build();
        }

        if (groupJoinRequestRepository.existsByGroupIdAndUserIdAndStatus
                (group.getId(), currentUser.getId(), Status.PENDING)) {
            log.info("Pending request already exists for user {} in group {}.", currentUser.getId(), group.getId());
            throw new RuntimeException("Your join request is already pending!");
        }

        GroupJoinRequest request = groupJoinRequestMapper.toGroupJoinRequest(currentUser, group);
        groupJoinRequestRepository.save(request);
        log.info("Join request successfully created. Request ID: {}, User: {}, Group: {}",
                request.getId(), currentUser.getUserName(), group.getName());
        return  GroupJoinRequestResponse.builder()
                .message("your Request has been Sent Successfully!")
                .status(Status.PENDING)
                .build();

    }
}



