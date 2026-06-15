package com.example.social.media.mapper;


import com.example.social.media.model.Group;
import com.example.social.media.model.GroupJoinRequest;
import com.example.social.media.model.User;
import com.example.social.media.response.GroupJoinRequestResponse;
import com.example.social.media.util.Status;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class GroupJoinRequestMapper {

    public GroupJoinRequest toGroupJoinRequest(User user, Group group) {
        if (user == null || group == null) {
            return null;
        }

        return GroupJoinRequest.builder()
                .user(user)
                .group(group)
                .status(Status.PENDING)
                .requestedAt(LocalDateTime.now())
                .build();
    }
    public GroupJoinRequestResponse toAcceptResponse(String userName, String groupName) {
        return GroupJoinRequestResponse.builder()
                .message(userName + " is now a member of " + groupName)
                .status(Status.ACCEPTED)
                .build();
    }

}