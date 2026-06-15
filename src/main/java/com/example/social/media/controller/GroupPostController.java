package com.example.social.media.controller;

import com.example.social.media.request.GroupPostRequest;
import com.example.social.media.response.GroupPostResponse;
import com.example.social.media.service.GroupPostService;
import com.example.social.media.util.RequestType;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/groupPost")
@RequiredArgsConstructor
public class GroupPostController {

    private final GroupPostService groupPostService;

    @PostMapping("/sharePost")
    public ResponseEntity<GroupPostResponse> createGroupPost(
            @RequestBody GroupPostRequest request) {

        return groupPostService.groupPostOperation(request);
    }

    @GetMapping("/fetchGroupPosts/{groupId}")
    public ResponseEntity<GroupPostResponse> fetchGroupPosts(
            @PathVariable Long groupId) {

        GroupPostRequest request = GroupPostRequest.builder()
                .requestType(RequestType.FETCH_GROUP_POST)
                .groupId(groupId)
                .build();

        return groupPostService.groupPostOperation(request);

    }

    @GetMapping("/fetchPendingGroupPosts/{groupId}")
    public ResponseEntity<GroupPostResponse> fetchPendingGroupPosts(
            @PathVariable Long groupId) {

        GroupPostRequest request = GroupPostRequest.builder()
                .requestType(RequestType.FETCH_PENDING_GROUP_POST)
                .groupId(groupId)
                .build();

        return groupPostService.groupPostOperation(request);

    }





}
