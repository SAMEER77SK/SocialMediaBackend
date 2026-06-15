package com.example.social.media.factories.groupPost;

import com.example.social.media.authentication.JwtUtil;
import com.example.social.media.mapper.GroupPostMapper;
import com.example.social.media.model.GroupPost;
import com.example.social.media.model.User;
import com.example.social.media.repository.GroupMemberRepository;
import com.example.social.media.repository.GroupPostRepository;
import com.example.social.media.request.GroupPostRequest;
import com.example.social.media.response.GroupPostResponse;
import com.example.social.media.util.RequestType;
import com.example.social.media.util.Role;
import com.example.social.media.util.Status;
import com.example.social.media.validations.Validations;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class RejectGroupPost implements GroupPostOperation{

    private final JwtUtil jwtUtil;
    private final Validations validations;
    private final GroupPostMapper groupPostMapper;
    private final GroupPostRepository groupPostRepository;
    private final GroupMemberRepository groupMemberRepository;


    @Override
    public RequestType getRequestType() {
        return RequestType.REJECT_GROUP_POST;
    }

    @Override
    public GroupPostResponse perform(GroupPostRequest groupPostRequest) {
        // fetching logged user
        User currentUser = jwtUtil.getCurrentUser();

        // fetching Post from group
        GroupPost groupPost =
                validations.getGroupPostById(groupPostRequest.getGroupPostId());

        // Admin check
        boolean isAdmin = groupMemberRepository
                .existsByGroupIdAndUserIdAndRole(
                        groupPost.getGroup().getId(),
                        currentUser.getId(),
                        Role.ADMIN
                );

        if (!isAdmin) {
            throw new RuntimeException("Only admin can reject posts");
        }

        // Only pending can be approved
        if (groupPost.getStatus() != Status.PENDING) {
            throw new RuntimeException("Only pending posts can be rejected");
        }

        groupPost.setStatus(Status.REJECTED);
        groupPost.setApprovedBy(currentUser);
        groupPost.setApprovedAt(LocalDateTime.now());

        // saving group Post
        GroupPost saved = groupPostRepository.save(groupPost);

        // Creating response
        GroupPostResponse response =
                groupPostMapper.toGroupPostResponse(saved);
        response.setMessage("Post has been rejected by admin: " + currentUser.getUserName());

        return response;
    }
    }

