package com.example.social.media.serviceImpl;


import com.example.social.media.factories.groupMember.GroupMemberFactory;
import com.example.social.media.factories.groupMember.GroupMemberOperation;
import com.example.social.media.request.GroupMemberRequest;
import com.example.social.media.response.GroupMemberResponse;
import com.example.social.media.service.GroupMemberService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class GroupMemberServiceImpl implements GroupMemberService {

    private final GroupMemberFactory groupMemberFactory;

    @Override
    public ResponseEntity<GroupMemberResponse> groupMemberOperation(GroupMemberRequest groupMemberRequest){
        GroupMemberOperation groupMemberOperation = groupMemberFactory.getGroupMemberOperation
                (groupMemberRequest.getRequestType());
        GroupMemberResponse groupMemberResponse = groupMemberOperation.perform(groupMemberRequest);
        return ResponseEntity.ok(groupMemberResponse);
    }



}
