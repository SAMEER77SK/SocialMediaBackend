package com.example.social.media.serviceImpl;

import com.example.social.media.factories.message.MessageFactory;
import com.example.social.media.model.ChatMessage;
import com.example.social.media.model.User;
import com.example.social.media.repository.ChatMessageRepository;
import com.example.social.media.repository.UserRepository;
import com.example.social.media.request.ChatMessageRequest;
import com.example.social.media.response.ChatMessageResponse;
import com.example.social.media.service.ChatMessageService;
import com.example.social.media.webSocket.ChatMessageDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * Implementation of ChatMessageService.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ChatMessageServiceImpl implements ChatMessageService {

    /** Repository for chat messages. */
    private final ChatMessageRepository chatMessageRepository;
    private final UserRepository userRepository;
    private final MessageFactory factory;
    private final FireBaseNotificationService fireBaseNotificationService;
    /**
     * Saves a chat message.
     *
     * @param chatMessageDto the chat message data transfer object
     */
    @Override
    public void saveMessage(ChatMessageDto chatMessageDto) {
        User sender = userRepository.findById(chatMessageDto.getSenderId()).orElseThrow(() -> {
            log.error("Sender with ID {} not found", chatMessageDto.getSenderId());
            return new RuntimeException("Sender not found");
        });

        User receiver = userRepository.findById(chatMessageDto.getReceiverId()).orElseThrow(() -> {
            log.error("receiver with ID {} not found", chatMessageDto.getReceiverId());
            return new RuntimeException("receiver not found");
        });

        ChatMessage chatMessage = ChatMessage.builder().sender(sender)
                .receiver(receiver)
                .content(chatMessageDto.getContent())
                .timestamp(LocalDateTime.now())
                .build();
        chatMessageRepository.save(chatMessage);
        log.info("Saved chat message from {} to {}", chatMessageDto.getSenderId(), chatMessageDto.getReceiverId());

        if (!receiver.getId().equals(sender.getId())) {
            try {
                fireBaseNotificationService.sendToUser(
                        receiver.getId(),
                        "New Message",
                        sender.getUserName() + ": " + chatMessageDto.getContent(),
                        "Message",
                        String.valueOf(sender.getId())
                );
            } catch (Exception e) {
                log.error("Failed to send FCM notification", e);
            }
        }
    }

    @Override
    public ResponseEntity<ChatMessageResponse> getChat(ChatMessageRequest request) {
        ChatMessageResponse chat = factory.getMessageOpertion(request.getRequestType()).perform(request);
        log.info("Fetched {} chat messages between {} and {}",chat.getChat().size(), request.getSenderId(), request.getReceiverId());
        return ResponseEntity.ok(chat);
    }
}
