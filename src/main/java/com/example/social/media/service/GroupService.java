package com.example.social.media.service;


import com.example.social.media.request.GroupCreationRequest;
import com.example.social.media.request.GroupRequest;
import com.example.social.media.response.GroupResponse;
import org.springframework.http.ResponseEntity;

public interface GroupService {

    ResponseEntity<GroupResponse> groupOperation(GroupRequest groupRequest);

    ResponseEntity<GroupResponse> createGroup(GroupCreationRequest groupRequest);
}



