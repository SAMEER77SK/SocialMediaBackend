package com.example.social.media.controller;


import com.example.social.media.request.GroupCreationRequest;
import com.example.social.media.request.GroupRequest;
import com.example.social.media.response.GroupResponse;
import com.example.social.media.service.GroupService;
import com.example.social.media.util.RequestType;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor

public class GroupController {

    private final GroupService groupService;

    @PostMapping(value = "/group",consumes = {"multipart/form-data"})
    public ResponseEntity<GroupResponse> createGroup(@ModelAttribute GroupCreationRequest groupRequest){
//        groupRequest.setRequestType(RequestType.CREATE);
        return groupService.createGroup(groupRequest);

    }

    @GetMapping("/fetchGroup/{id}")
    public ResponseEntity<GroupResponse> fetchGroup(@PathVariable Long id){
        GroupRequest build = GroupRequest.builder().requestType(RequestType.FETCH).groupId(id).build();
        return groupService.groupOperation(build);

    }
    @GetMapping("/fetchUserGroups")
    public ResponseEntity<GroupResponse> fetchUserGroups() {
        GroupRequest request = GroupRequest.builder()
                .requestType(RequestType.FETCH_USER_GROUPS)
                .build();

        return groupService.groupOperation(request);
    }
}
