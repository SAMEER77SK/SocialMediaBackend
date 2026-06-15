package com.example.social.media.service;


import com.example.social.media.request.GroupMessageRequest;
import com.example.social.media.response.GroupAllMsgResponse;
import com.example.social.media.response.GroupMessageResponse;
import com.example.social.media.webSocket.GroupMessageDto;
import org.springframework.http.ResponseEntity;

public interface GroupMessageService {

    void sendGroupMessages(GroupMessageDto groupMessageDto);

    ResponseEntity<GroupAllMsgResponse> getGroupChat(GroupMessageRequest groupMessageRequest);
}
