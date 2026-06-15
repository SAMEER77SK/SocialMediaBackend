package com.example.social.media.controller;

import com.example.social.media.authentication.JwtUtil;
import com.example.social.media.request.ChatMessageRequest;
import com.example.social.media.request.PaginationRequest;
import com.example.social.media.response.ChatMessageResponse;
import com.example.social.media.service.ChatMessageService;
import com.example.social.media.util.RequestType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/message")
@CrossOrigin(origins = "*")
public class ChatController {

    private final ChatMessageService chatMessageService;

    @GetMapping("/getChat/{userId}")
    public ResponseEntity<ChatMessageResponse> getChatMessagesForUser(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "0") Long pageNumber,
            @RequestParam(defaultValue = "10") Long pageSize
    ) {
        PaginationRequest paginationRequest = PaginationRequest.builder()
                .pageNumber(pageNumber.intValue())
                .pageSize(pageSize.intValue())
                .build();
        ChatMessageRequest request = ChatMessageRequest.builder().paginationRequest(paginationRequest).requestType(RequestType.FETCH_ALL).senderId(JwtUtil.getCurrentUserId()).receiverId(userId).build();
        return chatMessageService.getChat(request);
    }

}
