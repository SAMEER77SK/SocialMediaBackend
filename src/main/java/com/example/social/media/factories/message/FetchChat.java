package com.example.social.media.factories.message;

import com.example.social.media.mapper.ChatMessageMapper;
import com.example.social.media.model.ChatMessage;
import com.example.social.media.redis.ChatCacheService;
import com.example.social.media.redis.KeyCreationService;
import com.example.social.media.repository.ChatMessageRepository;
import com.example.social.media.request.ChatMessageRequest;
import com.example.social.media.request.PaginationRequest;
import com.example.social.media.response.ChatMessageResponse;
import com.example.social.media.util.RequestType;
import com.example.social.media.validations.Validations;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class FetchChat implements MessageOperation {

    private final ChatMessageRepository chatMessageRepository;
    private final ChatMessageMapper chatMessageMapper;
    private final Validations validations;
    private final ChatCacheService chatCacheService;

    @Override
    public RequestType getRequestType() {
        return RequestType.FETCH_ALL;
    }
    @Override
    @Transactional
    public ChatMessageResponse perform(ChatMessageRequest request) {
        log.info("Performing FetchChat operation for request: {}", request);
        // Implementation logic to fetch chat messages goes here
        PaginationRequest paginationRequest = request.getPaginationRequest();
        String key = KeyCreationService.createChatKey(request.getSenderId(), request.getReceiverId(), paginationRequest.getPageNumber(), paginationRequest.getPageSize());
        //check in redis cache
        ChatMessageResponse cachedChat = chatCacheService.getChatFromRedis(key);
        if (cachedChat != null) {
            log.info("Returning cached chat messages for key: {}", key);
            return cachedChat;
        }
        ///fetch page of chat messages between sender and receiver
        Pageable pageable = validations.createPageable(paginationRequest);
        Page<ChatMessage> page = chatMessageRepository.findBySenderIdAndReceiverId(
                request.getSenderId(), request.getReceiverId(),pageable);
        log.info("Fetched chat messages page: number {}, size {}, totalElements {}, totalPages {}",
                page.getNumber(), page.getSize(), page.getTotalElements(), page.getTotalPages());

        ///get content of the page
        List<ChatMessage> chat = page.getContent();
        log.info("Fetched {} chat messages between senderId {} and receiverId {}",
                chat.size(), request.getSenderId(), request.getReceiverId());

        ///map chat messages to response DTOs
        List<ChatMessageResponse> chatResponse = chat.stream().map(chatMessageMapper::convert).toList();
        log.info("Mapped chat messages to response DTOs");

        ///mark messages as read
        chatMessageRepository.markMessagesAsRead(request.getSenderId(), request.getReceiverId(), LocalDateTime.now());
        log.info("Marked messages as read between senderId {} and receiverId {}",
                request.getSenderId(), request.getReceiverId());

        return ChatMessageResponse.builder()
                .chat(chatResponse)
                .message("Chat fetched successfully")
                .pageNumber(page.getNumber())
                .pageSize(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .build();
    }
}
