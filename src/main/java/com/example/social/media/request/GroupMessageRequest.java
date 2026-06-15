package com.example.social.media.request;


import com.example.social.media.util.RequestType;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GroupMessageRequest {

    private RequestType requestType;
    private Long groupId;
    private Long senderId;

}
