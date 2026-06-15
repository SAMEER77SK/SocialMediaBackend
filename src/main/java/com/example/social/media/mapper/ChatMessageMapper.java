package com.example.social.media.mapper;

import com.example.social.media.model.ChatMessage;
import com.example.social.media.response.ChatMessageResponse;
import org.springframework.stereotype.Component;

@Component
public class ChatMessageMapper {
    public ChatMessageResponse convert(ChatMessage chatMessage){
        return ChatMessageResponse.builder()
                .id(chatMessage.getId())
                .senderId(chatMessage.getSender().getId())
                .receiverId(chatMessage.getReceiver().getId())
                .content(chatMessage.getContent())
                .timestamp(chatMessage.getTimestamp().toString())
                .build();
    }
}
