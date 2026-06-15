package com.example.social.media.service;


import com.example.social.media.request.GroupMemberRequest;
import com.example.social.media.response.GroupMemberResponse;
import org.springframework.http.ResponseEntity;

public interface GroupMemberService {


    ResponseEntity<GroupMemberResponse> groupMemberOperation(GroupMemberRequest groupMemberRequest);

}

