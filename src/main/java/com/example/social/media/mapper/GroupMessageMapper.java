package com.example.social.media.mapper;


import com.example.social.media.model.Group;
import com.example.social.media.model.GroupMessage;
import com.example.social.media.model.User;
import com.example.social.media.response.GroupMessageResponse;
import com.example.social.media.webSocket.GroupMessageDto;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class GroupMessageMapper {

    public GroupMessage toGroupMessage(GroupMessageDto groupMessageDto ,Group group,User sender) {
        return
                GroupMessage.builder()
                        .group(group)
                        .sender(sender)
                        .content(groupMessageDto.getContent())
                        .sentAt(LocalDateTime.now())
                        .build();
    }

    public GroupMessageResponse toGroupMessageResponse(GroupMessage groupMessage) {
        return GroupMessageResponse.builder()
                .id(groupMessage.getId())
                .groupId(groupMessage.getGroup().getId())
                .senderId(groupMessage.getSender().getId())
                .senderName(groupMessage.getSender().getUserName())
                .content(groupMessage.getContent())
                .sentAt(groupMessage.getSentAt())
                .build();
    }
}
