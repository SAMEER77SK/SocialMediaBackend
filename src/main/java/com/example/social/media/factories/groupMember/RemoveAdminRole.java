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
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RemoveAdminRole implements GroupMemberOperation {

    private final GroupMemberRepository groupMemberRepository;
    private final GroupMemberMapper groupMemberMapper;
    private final Validations validations;

    @Override
    public RequestType getRequestType() {
        return RequestType.REMOVE_ADMIN;
    }

    @Override
    @Transactional
    public GroupMemberResponse perform(GroupMemberRequest groupMemberRequest) {

        User currentUser = JwtUtil.getCurrentUser();
        Group group = validations.getGroupById(groupMemberRequest.getGroupId());

        // Only Creator Can Remove Admin Role
        boolean isCreator = group.getCreatedBy().getId().equals(currentUser.getId());

        if (!isCreator) {
            throw new RuntimeException(" Only the Group Creator can remove Admin roles.");
        }

        // Fetching The User To Remove Admin Role
        GroupMember targetedMember = groupMemberRepository.findByGroupIdAndUserId
                        (group.getId(), groupMemberRequest.getUserId())
                .orElseThrow(() -> new RuntimeException("User is not a member of this group"));

        // Checking The User is Already a member
        if (Role.MEMBER.equals(targetedMember.getRole())) {
            throw new RuntimeException("User is already a normal member.");
        }

        // Setting The Role of Admin to a Member
        targetedMember.setRole(Role.MEMBER);
        GroupMember saved = groupMemberRepository.save(targetedMember);

        // 5. Response
        return groupMemberMapper.toGroupMemberResponse(saved);
    }
}