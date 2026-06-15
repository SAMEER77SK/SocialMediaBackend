package com.example.social.media.webSocket;


import com.example.social.media.service.GroupMessageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Controller;

@Controller
@RequiredArgsConstructor
@Slf4j
public class GroupMessageController {
    private final GroupMessageService groupMessageService;

    @MessageMapping("sendGroupMessage")
    public void sendGroupMessage(@Payload GroupMessageDto groupMessageDto) {
        groupMessageService.sendGroupMessages(groupMessageDto);

    }

}
