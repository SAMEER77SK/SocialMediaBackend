package com.example.social.media.serviceImpl;


import com.example.social.media.authentication.JwtUtil;
import com.example.social.media.factories.group.GroupFactory;
import com.example.social.media.factories.group.GroupOperation;
import com.example.social.media.mapper.GroupMapper;
import com.example.social.media.mapper.GroupMemberMapper;
import com.example.social.media.model.Group;
import com.example.social.media.model.GroupMember;
import com.example.social.media.model.User;
import com.example.social.media.repository.GroupMemberRepository;
import com.example.social.media.repository.GroupRepository;
import com.example.social.media.request.GroupCreationRequest;
import com.example.social.media.request.GroupRequest;
import com.example.social.media.response.GroupResponse;
import com.example.social.media.service.GroupService;
import com.example.social.media.validations.Validations;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class GroupServiceImpl implements GroupService {

    private final GroupFactory groupFactory;
    private final GroupMapper groupMapper;
    private final Validations validations;
    private final GroupMemberMapper groupMemberMapper;
    private final GroupRepository groupRepository;
    private final GroupMemberRepository groupMemberRepository;

    @Override
    public ResponseEntity<GroupResponse> groupOperation(GroupRequest groupRequest){

        GroupOperation groupOperation = groupFactory.getGroupOperation(groupRequest.getRequestType());

        GroupResponse groupResponse = groupOperation.perform(groupRequest);
        return ResponseEntity.ok(groupResponse);

    }

    @Override
    @Transactional
    public ResponseEntity<GroupResponse> createGroup(GroupCreationRequest groupRequest) {

        User creator = JwtUtil.getCurrentUser();

        Group group = groupMapper.toGroup(groupRequest, creator);
        Group savedGroup = groupRepository.save(group);

        log.info("Group created successfully with id {}", savedGroup.getId());

        GroupMember admin = groupMemberMapper.toGroupAdmin(savedGroup, creator);
        groupMemberRepository.save(admin);
        log.info("{} with userId {} is the creator of the group",creator.getUserName(),creator.getId());

        if (groupRequest.getUserIds() != null && !groupRequest.getUserIds().isEmpty()) {
            for (Long userId : groupRequest.getUserIds()) {
                User memberUser = validations.getUserFromDataBase(userId);

                GroupMember member = groupMemberMapper.toGroupMember(savedGroup, memberUser);

                groupMemberRepository.save(member);
                log.info("Creating group member with id: {} in group {}" ,member.getId(), group.getId());
            }
            log.info("GroupMember Created Successfully");
        }

        GroupResponse groupResponse = groupMapper.toGroupResponse(savedGroup);
        return ResponseEntity.ok(groupResponse);
    }

}




