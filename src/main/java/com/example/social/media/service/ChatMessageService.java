package com.example.social.media.service;

import com.example.social.media.request.ChatMessageRequest;
import com.example.social.media.response.ChatMessageResponse;
import com.example.social.media.webSocket.ChatMessageDto;
import org.springframework.http.ResponseEntity;

public interface ChatMessageService {
    void saveMessage(ChatMessageDto chatMessageDto);

    ResponseEntity<ChatMessageResponse> getChat(ChatMessageRequest request);
}
