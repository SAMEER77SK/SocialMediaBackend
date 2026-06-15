package com.example.social.media.factories.groupJoinRequest;

import com.example.social.media.authentication.JwtUtil;
import com.example.social.media.model.GroupJoinRequest;
import com.example.social.media.model.User;
import com.example.social.media.repository.GroupJoinRequestRepository;
import com.example.social.media.repository.GroupMemberRepository;
import com.example.social.media.request.GroupJoinRequestDto;
import com.example.social.media.response.GroupJoinRequestResponse;
import com.example.social.media.util.RequestType;
import com.example.social.media.util.Role;
import com.example.social.media.util.Status;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
@Slf4j
public class RejectGroupJoinRequest implements GroupJoinRequestOperation {

    private final GroupJoinRequestRepository groupJoinRequestRepository;
    private final GroupMemberRepository groupMemberRepository;

    @Override
    public RequestType getRequestType() {
        return RequestType.REJECT_JOIN_REQUEST;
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
            log.warn("User {} tried to reject request but is NOT an admin", currentUser.getUserName());
            throw new RuntimeException("Only Admins can reject join requests!");
        }

        joinRequest.setStatus(Status.REJECTED);
        joinRequest.setReviewedBy(currentUser);
        joinRequest.setReviewedAt(LocalDateTime.now());

        groupJoinRequestRepository.save(joinRequest);

        log.info("Request ID: {} has been REJECTED by Admin: {}", joinRequest.getId(), currentUser.getUserName());

        return GroupJoinRequestResponse.builder()
                .message("Join request from " + joinRequest.getUser().getUserName() + " has been rejected.")
                .status(Status.REJECTED)
                .build();
    }
}