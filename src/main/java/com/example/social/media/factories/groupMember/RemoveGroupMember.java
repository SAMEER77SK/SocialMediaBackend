package com.example.social.media.factories.groupMember;


import com.example.social.media.authentication.JwtUtil;
import com.example.social.media.mapper.GroupMemberMapper;
import com.example.social.media.model.Group;
import com.example.social.media.model.GroupMember;
import com.example.social.media.model.User;
import com.example.social.media.repository.GroupMemberRepository;
import com.example.social.media.repository.UserRepository;
import com.example.social.media.request.GroupMemberRequest;
import com.example.social.media.response.GroupMemberResponse;
import com.example.social.media.util.RequestType;
import com.example.social.media.util.Role;
import com.example.social.media.validations.Validations;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RemoveGroupMember implements GroupMemberOperation {

    private final GroupMemberRepository groupMemberRepository;
    private final GroupMemberMapper groupMemberMapper;
    private final UserRepository userRepository;
    private final Validations validations;


    @Override
    public RequestType getRequestType() {
        return RequestType.REMOVE_MEMBER;
    }

    @Override
    @Transactional
    public GroupMemberResponse perform(GroupMemberRequest groupMemberRequest) {

        // Fetching currentUser and Group
        User currentUser = JwtUtil.getCurrentUser();
        Group group = validations.getGroupById(groupMemberRequest.getGroupId());

        // finding Role
        GroupMember requestMember = groupMemberRepository.findByGroupIdAndUserId(group.getId(), currentUser.getId())
                .orElseThrow(() -> new RuntimeException("You are not a member of this group"));

        boolean isCreator = group.getCreatedBy().getId().equals(currentUser.getId());
        boolean isAdmin = Role.ADMIN.equals(requestMember.getRole());

        // Applying Condition that only Admin and Creator can Remove Members
        if (!isCreator && !isAdmin) {
            throw new RuntimeException("Access Denied: Only Admins or Creator can remove members");
        }

        // Finding User To Remove
        GroupMember targetToRemove = groupMemberRepository.findByGroupIdAndUserId(group.getId(), groupMemberRequest.getUserId())
                .orElseThrow(() -> new RuntimeException("The user you are trying to remove is not in this group"));

        boolean targetIsCreator = group.getCreatedBy().getId().equals(targetToRemove.getUser().getId());
        boolean targetIsAdmin = Role.ADMIN.equals(targetToRemove.getRole());

        // Protecting The GroupCreator
        if (targetIsCreator) {
            throw new RuntimeException("Validation Error: Group Creator cannot be removed");
        }

        // Admin Can Only Remove Member
        if (isAdmin && !isCreator && targetIsAdmin) {
            throw new RuntimeException("Access Denied: Admins cannot remove other Admins. Only Creator can.");
        }

        // Delete
        groupMemberRepository.delete(targetToRemove);

        // Response
        return groupMemberMapper.toRemoveResponse(
                targetToRemove.getUser().getId(),
                targetToRemove.getUser().getUserName()
        );
    }
}
