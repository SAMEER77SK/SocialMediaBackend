package com.example.social.media.controller;



import com.example.social.media.authentication.JwtUtil;
import com.example.social.media.request.GroupMemberRequest;
import com.example.social.media.response.GroupMemberResponse;
import com.example.social.media.service.GroupMemberService;
import com.example.social.media.util.RequestType;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class GroupMemberController {

    private final GroupMemberService groupMemberService;
    private final JwtUtil jwtUtil;

    @PostMapping("/addGroupMember")
    public ResponseEntity<GroupMemberResponse> groupMemberOperation(
            @RequestBody GroupMemberRequest groupMemberRequest) {

        Long groupId = groupMemberRequest.getGroupId();

        ResponseEntity<GroupMemberResponse> groupMemberResponseResponseEntity =
                groupMemberService.groupMemberOperation
                        (groupMemberRequest);
        return groupMemberResponseResponseEntity;

    }

    @GetMapping("/members/{groupId}")
    public ResponseEntity<GroupMemberResponse> fetchAllMembers(@PathVariable Long groupId) {

        GroupMemberRequest request = GroupMemberRequest.builder()
                .requestType(RequestType.FETCH_ALL_GROUP_MEMBERS)
                .groupId(groupId)
                .build();
        return groupMemberService.groupMemberOperation(request);
    }
    @PostMapping("/leave")
    public ResponseEntity<GroupMemberResponse> leaveGroup(@RequestBody GroupMemberRequest request) {
      return groupMemberService.groupMemberOperation(request);

    }

}
