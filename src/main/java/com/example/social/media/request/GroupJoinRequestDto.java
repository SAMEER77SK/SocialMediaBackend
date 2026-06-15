package com.example.social.media.request;

import com.example.social.media.util.RequestType;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class GroupJoinRequestDto {
    private RequestType requestType;
    private Long groupId;
    private Long requestId;

}
