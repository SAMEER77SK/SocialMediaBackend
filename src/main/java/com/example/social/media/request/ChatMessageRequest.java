package com.example.social.media.request;

import com.example.social.media.util.RequestType;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChatMessageRequest {
    private RequestType requestType;
    private Long senderId;
    private Long receiverId;

    private Long id;// For getById , update and delete operations
    private PaginationRequest paginationRequest;// For fetch all operations
}
