package com.example.social.media.webSocket;

import com.example.social.media.authentication.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/ws-debug")
@RequiredArgsConstructor
public class WebSocketDebugController {

    private final SimpMessagingTemplate messagingTemplate;

    @GetMapping("/test/{userId}")
    public String testMessage(@PathVariable Long userId) {
        ChatMessageDto testMessage = new ChatMessageDto();
        testMessage.setSenderId(JwtUtil.getCurrentUserId());
        testMessage.setReceiverId(userId);
        testMessage.setContent("Test message from server");

        messagingTemplate.convertAndSend("/queue/" + userId, testMessage);
        return "Test message sent to queue/" + userId;
    }
}
