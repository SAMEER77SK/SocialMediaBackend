package com.example.social.media.webSocket;

import com.example.social.media.exceptionalHandling.ResourceNotFoundException;
import com.example.social.media.service.ChatMessageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

@Controller
@RequiredArgsConstructor
@Slf4j
public class MessageController {
    private final SimpMessagingTemplate messagingTemplate;
    private final ChatMessageService chatMessageService;
    /**
     * Handles messages sent from clients to /app/chat.sendMessage
     * and forwards them to the receiver’s private queue.
     */
    @MessageMapping("/sendMessage")
    public void sendMessage(@Payload ChatMessageDto chatMessageDto){
        // receiver's private queue: /queue/{receiverId}
        if (chatMessageDto.getReceiverId() == null) {
            log.error("Receiver ID is null in the chat message DTO");
            throw new ResourceNotFoundException("Receiver ID cannot be null");
        }
        chatMessageDto.setCount(1); // for unread message count
        String destination = "/queue/" + chatMessageDto.getReceiverId();
        log.info("Forwarding message to destination: {}", destination);
        messagingTemplate.convertAndSend(destination, chatMessageDto);
        chatMessageService.saveMessage(chatMessageDto);
    }

}
