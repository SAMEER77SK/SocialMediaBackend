package com.example.social.media.factories.groupMember;


import com.example.social.media.authentication.JwtUtil;
import com.example.social.media.mapper.GroupMemberMapper;
import com.example.social.media.model.Group;
import com.example.social.media.model.GroupMember;
import com.example.social.media.model.User;
import com.example.social.media.repository.GroupMemberRepository;
import com.example.social.media.request.GroupMemberRequest;
import com.example.social.media.response.GroupMemberResponse;
import com.example.social.media.service.GroupMemberService;
import com.example.social.media.util.RequestType;
import com.example.social.media.util.Role;
import com.example.social.media.validations.Validations;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CreateGroupMember implements GroupMemberOperation {

    private final Validations validations;
    private final GroupMemberMapper groupMemberMapper;
    private final GroupMemberRepository groupMemberRepository;

    @Override
    public RequestType getRequestType() {
        return RequestType.CREATE;
    }
    @Override
    public GroupMemberResponse perform(GroupMemberRequest groupMemberRequest) {

        User currentUser = JwtUtil.getCurrentUser();

        Group group = validations.getGroupById(groupMemberRequest.getGroupId());

        boolean isCreator = group.getCreatedBy().getId().equals(currentUser.getId());

        boolean isAdmin = groupMemberRepository.findByGroupIdAndUserIdAndRole
                (group.getId(), currentUser.getId(), Role.ADMIN).isPresent();

        if (!isCreator && !isAdmin) {
            throw new RuntimeException("You are not allowed to add members");
        }
        User member = validations.getUserFromDataBase(groupMemberRequest.getUserId());

        if (groupMemberRepository.existsByGroupIdAndUserId(groupMemberRequest.getGroupId(), member.getId())) {
            throw new RuntimeException("User is already a member ");
        }

        GroupMember createMember = groupMemberMapper.toGroupMember(group, member);
        group.addMember(createMember);

        GroupMember savedMember = groupMemberRepository.save(createMember);
        return groupMemberMapper.toGroupMemberResponse(savedMember);

    }
}
