package com.example.social.media.factories.groupMember;


import com.example.social.media.authentication.JwtUtil;
import com.example.social.media.mapper.GroupMemberMapper;
import com.example.social.media.model.Group;
import com.example.social.media.model.GroupMember;
import com.example.social.media.model.User;
import com.example.social.media.repository.GroupMemberRepository;
import com.example.social.media.request.GroupMemberRequest;
import com.example.social.media.response.GroupMemberResponse;
import com.example.social.media.util.RequestType;
import com.example.social.media.util.Role;
import com.example.social.media.validations.Validations;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class MakeGroupAdmin implements GroupMemberOperation {

    private final GroupMemberRepository groupMemberRepository;
    private final GroupMemberMapper groupMemberMapper;
    private final Validations validations;
    private final JwtUtil jwtUtil;


    @Override
    public RequestType getRequestType() {
        return RequestType.MAKE_ADMIN;
    }

    @Override
    public GroupMemberResponse perform(GroupMemberRequest groupMemberRequest) {

        User currentUser = jwtUtil.getCurrentUser();
        Group group = validations.getGroupById(groupMemberRequest.getGroupId());

        boolean isCreator = group.getCreatedBy().getId().equals(currentUser.getId());
        boolean isAdmin = groupMemberRepository.findByGroupIdAndUserIdAndRole
                (group.getId(), currentUser.getId(), Role.ADMIN).isPresent();

        if (!isCreator && !isAdmin) {
            throw new RuntimeException("You are not allowed to make Admin");
        }

        boolean isTargetMember = groupMemberRepository.existsByGroupIdAndUserId
                (groupMemberRequest.getGroupId(), groupMemberRequest.getUserId());
        if (!isTargetMember) {
            throw new RuntimeException("user is not a Member of this Group");
        }

        GroupMember targetedMember = groupMemberRepository.findByGroupIdAndUserId
                        (groupMemberRequest.getGroupId(), groupMemberRequest.getUserId())
                .orElseThrow(()->new RuntimeException("Member not found"));

        if(targetedMember.getRole().equals(Role.ADMIN)) {
            throw new RuntimeException("User is already an Admin");
        }

        targetedMember.setRole(Role.ADMIN);
        GroupMember saved = groupMemberRepository.save(targetedMember);
        log.info("{} is Admin Now ",saved.getUser().getUserName());
        return groupMemberMapper.toGroupMemberResponse(saved);

    }
}

