package com.example.social.media.factories.groupPost;

import com.example.social.media.authentication.JwtUtil;
import com.example.social.media.mapper.GroupPostMapper;
import com.example.social.media.model.Group;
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

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class FetchPendingGroupPosts implements GroupPostOperation{
    private final Validations validations;
    private final GroupPostMapper groupPostMapper;
    private final GroupPostRepository groupPostRepository;
    private final GroupMemberRepository groupMemberRepository;
    @Override
    public RequestType getRequestType() {
        return RequestType.FETCH_PENDING_GROUP_POST;
    }

    @Override
    public GroupPostResponse perform(GroupPostRequest request) {
        User currentUser = JwtUtil.getCurrentUser();

        Group group =  validations.getGroupById(request.getGroupId());

        boolean isAdmin = groupMemberRepository.findByGroupIdAndUserIdAndRole
                (group.getId(), currentUser.getId(), Role.ADMIN).isPresent();

        if (!isAdmin) {
            log.error("Unauthorized access: User {} is not an admin of group {}",
                    JwtUtil.getCurrentUserId(), request.getGroupId());
            throw new RuntimeException("Only Admin Can Access Pending Group Posts");
        }

        List<GroupPost> groupPosts =
                groupPostRepository.findByGroupIdAndStatusOrderByCreatedAtDesc(
                        request.getGroupId(),
                        Status.PENDING
                );

        List<GroupPostResponse> responses = groupPosts.stream()
                .map(groupPostMapper::toGroupPostResponse)
                .toList();

        return GroupPostResponse.builder()
                .groupId(request.getGroupId())
                .posts(responses)
                .message("Pending Group posts fetched successfully")
                .build();
    }

}

