package com.example.social.media.factories.groupJoinRequest;



import com.example.social.media.authentication.JwtUtil;
import com.example.social.media.mapper.GroupJoinRequestMapper;
import com.example.social.media.mapper.GroupMemberMapper;
import com.example.social.media.model.*;
import com.example.social.media.repository.GroupJoinRequestRepository;
import com.example.social.media.repository.GroupMemberRepository;
import com.example.social.media.request.GroupJoinRequestDto;
import com.example.social.media.response.GroupJoinRequestResponse;
import com.example.social.media.util.RequestType;
import com.example.social.media.util.Role;
import com.example.social.media.util.Status;
import com.example.social.media.validations.Validations;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
@Slf4j
public class AcceptGroupJoinRequest implements GroupJoinRequestOperation {

    private final GroupJoinRequestRepository groupJoinRequestRepository;
    private final GroupMemberRepository groupMemberRepository;
    private final GroupMemberMapper groupMemberMapper;
    private final GroupJoinRequestMapper groupJoinRequestMapper;
    private final Validations validations;

    @Override
    public RequestType getRequestType() {
        return RequestType.ACCEPT;
    }

    @Override
    @Transactional
    public GroupJoinRequestResponse perform(GroupJoinRequestDto dto) {
        User currentUser = JwtUtil.getCurrentUser();

        GroupJoinRequest joinRequest = groupJoinRequestRepository.findById(dto.getRequestId())
                .orElseThrow(() -> new RuntimeException("Request not found!"));

        boolean isAdmin = groupMemberRepository.existsByGroupIdAndUserIdAndRole(
                joinRequest.getGroup().getId(),
                currentUser.getId(),
                Role.ADMIN
        );

        if (!isAdmin) {
            log.warn("User {} tried to accept request but is NOT an admin", currentUser.getUserName());
            throw new RuntimeException("Only Admins can accept join requests!");
        }

        joinRequest.setStatus(Status.ACCEPTED);
        joinRequest.setReviewedBy(currentUser);
        joinRequest.setReviewedAt(LocalDateTime.now());
        groupJoinRequestRepository.save(joinRequest);

        GroupMember newMember = groupMemberMapper.toGroupMember(joinRequest.getGroup(), joinRequest.getUser());
        groupMemberRepository.save(newMember);

        return GroupJoinRequestResponse.builder()
                .message(joinRequest.getUser().getUserName() + " is now a member of " + joinRequest.getGroup().getName())
                .status(Status.ACCEPTED)
                .build();
    }
}


