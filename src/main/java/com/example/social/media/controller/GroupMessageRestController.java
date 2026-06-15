package com.example.social.media.controller;


import com.example.social.media.request.GroupMessageRequest;
import com.example.social.media.response.GroupAllMsgResponse;
import com.example.social.media.response.GroupMessageResponse;
import com.example.social.media.service.GroupMessageService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/groupMessage")
@CrossOrigin(origins = "*")
public class GroupMessageRestController {

    private final GroupMessageService groupMessageService;

    @PostMapping("getGroupChat")
    public ResponseEntity<GroupAllMsgResponse> getGroupChat(@RequestBody GroupMessageRequest groupMessageRequest){
        return groupMessageService.getGroupChat(groupMessageRequest);
    }
}


