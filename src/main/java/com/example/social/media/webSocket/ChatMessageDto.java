package com.example.social.media.webSocket;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class ChatMessageDto {
    private Long senderId;
    private Long receiverId;
    private String content;
//    private String timestamp;
    private Integer count; // for unread message count
}
