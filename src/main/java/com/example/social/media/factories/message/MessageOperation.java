package com.example.social.media.factories.message;

import com.example.social.media.request.ChatMessageRequest;
import com.example.social.media.response.ChatMessageResponse;
import com.example.social.media.util.RequestType;
import com.example.social.media.webSocket.ChatMessageDto;

public interface MessageOperation {
    RequestType getRequestType();
    ChatMessageResponse perform(ChatMessageRequest request);
}
