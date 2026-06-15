package com.example.social.media.factories.groupPost;

import com.example.social.media.authentication.JwtUtil;
import com.example.social.media.mapper.GroupPostMapper;
import com.example.social.media.model.Group;
import com.example.social.media.model.GroupPost;
import com.example.social.media.model.Post;
import com.example.social.media.model.User;
import com.example.social.media.repository.GroupMemberRepository;
import com.example.social.media.repository.GroupPostRepository;
import com.example.social.media.request.GroupPostRequest;
import com.example.social.media.response.GroupPostResponse;
import com.example.social.media.util.*;
import com.example.social.media.validations.Validations;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class SharePost implements GroupPostOperation {
    private final JwtUtil jwtUtil;
    private final Validations validations;
    private final GroupPostMapper groupPostMapper;
    private final GroupPostRepository groupPostRepository;
    private final GroupMemberRepository groupMemberRepository;


    @Override
    public RequestType getRequestType() {
        return RequestType.SHARE_POST;
    }

    @Override
    public GroupPostResponse perform(GroupPostRequest groupPostRequest) {

        User currentUser = jwtUtil.getCurrentUser();
        Post post = validations.getPostFromDataBase(groupPostRequest.getPostId());


        if (post.getVisibility() != Visibility.ALL) {
            throw new RuntimeException("You cannot share a private post");
        }

        boolean anyPending = false;
        boolean anyAccepted = false;


        for (Long groupId : groupPostRequest.getGroupIds()) {

            Group group = validations.getGroupById(groupId);


            boolean isMember = groupMemberRepository
                    .existsByGroupIdAndUserId(group.getId(), currentUser.getId());

            if (!isMember) {
                log.warn("User {} is not a member of group {}", currentUser.getId(), group.getId());
                continue;
            }


            boolean isAdmin = groupMemberRepository
                    .existsByGroupIdAndUserIdAndRole(group.getId(), currentUser.getId(), Role.ADMIN);


            Status finalStatus;
            if (group.getPostPolicy() == PostPolicy.ADMIN_APPROVAL && !isAdmin) {
                finalStatus = Status.PENDING;
                anyPending = true;
            } else {
                finalStatus = Status.ACCEPTED;
                anyAccepted = true;
            }

            // Create GroupPost
            GroupPost groupPost = groupPostMapper
                    .toGroupPost(group, post, currentUser, finalStatus);

            //  Auto approval if accepted
            if (finalStatus == Status.ACCEPTED) {
                groupPost.setApprovedBy(currentUser);
                groupPost.setApprovedAt(LocalDateTime.now());
            }

            groupPostRepository.save(groupPost);
        }
        String message;

        if (anyPending && anyAccepted) {
            message = "Some posts shared, some are pending for admin approval";
        } else if (anyPending) {
            message = "Post sent for admin approval";
        } else if (anyAccepted) {
            message = "Post shared successfully";
        } else {
            message = "Post not shared in any group";
        }

        return GroupPostResponse.builder()
                .message(message)
                .build();
    }
}
