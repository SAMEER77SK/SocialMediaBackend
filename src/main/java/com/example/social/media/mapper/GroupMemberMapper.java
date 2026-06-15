package com.example.social.media.mapper;


import com.example.social.media.model.Group;
import com.example.social.media.model.GroupMember;
import com.example.social.media.model.User;
import com.example.social.media.response.GroupMemberResponse;
import com.example.social.media.util.Role;
import com.example.social.media.util.Status;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class GroupMemberMapper {

    public GroupMember toGroupAdmin(Group group, User user ) {
        return GroupMember.builder()
                .group(group)
                .user(user)
                .role(Role.ADMIN)
                .status(Status.ACCEPTED)
                .build();
    }

    public GroupMember toGroupMember(Group group, User user ) {
        return GroupMember.builder()
                .group(group)
                .user(user)
                .role(Role.MEMBER)
                .status(Status.ACCEPTED)
                .joinedAt(LocalDateTime.now())
                .build();
    }
    public GroupMemberResponse toGroupMemberResponse(GroupMember groupMember) {
        return GroupMemberResponse.builder()
                .memberId(groupMember.getId())
                .userId(groupMember.getUser().getId())
                .userName(groupMember.getUser().getUserName())
                .status(groupMember.getStatus())
                .role(groupMember.getRole())
                .joinedAt(groupMember.getJoinedAt())
                .build();
    }
    public GroupMemberResponse toRemoveResponse(Long userId, String userName) {
        return GroupMemberResponse.builder()
                .userId(userId)
                .userName(userName)
                .status(Status.REMOVED)
                .build();
    }

    public List<GroupMemberResponse> toGroupMemberResponseList(List<GroupMember> members) {
        return members.stream()
                .map(member -> GroupMemberResponse.builder()
                        .memberId(member.getId())
                        .userId(member.getUser().getId())
                        .profilePicture(member.getUser().getProfilePicUrl())
                        .userName(member.getUser().getUserName())
                        .role(member.getRole())
                        .build())
                        .toList();
    }
    public GroupMemberResponse toLeaveResponse(Long userId, String userName, String groupName) {
        return GroupMemberResponse.builder()
                .userId(userId)
                .userName(userName)
                .status(Status.LEAVED)
                .build();

    }
}

