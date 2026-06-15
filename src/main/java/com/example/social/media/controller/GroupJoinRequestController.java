package com.example.social.media.controller;



//import com.example.social.media.factories.groupJoinRequest.GroupJoinRequestFactory;
import com.example.social.media.request.GroupJoinRequestDto;
import com.example.social.media.response.GroupJoinRequestResponse;
import com.example.social.media.service.GroupJoinRequestService;
import com.example.social.media.util.RequestType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/requests")
@RequiredArgsConstructor
public class GroupJoinRequestController {

    private final GroupJoinRequestService groupJoinRequestService;

    @PostMapping("/JoinGroup")
    public ResponseEntity<GroupJoinRequestResponse> handleGroupRequest(@RequestBody GroupJoinRequestDto dto) {

        return groupJoinRequestService.processRequest(dto);

    }

    @PostMapping("/accept")
    public ResponseEntity<GroupJoinRequestResponse> acceptRequest(@RequestBody GroupJoinRequestDto dto) {
        dto.setRequestType(RequestType.ACCEPT);
        return groupJoinRequestService.processRequest(dto);
    }
}

