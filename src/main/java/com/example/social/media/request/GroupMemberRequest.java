package com.example.social.media.request;


import com.example.social.media.util.GroupType;
import com.example.social.media.util.RequestType;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GroupMemberRequest {
    private RequestType requestType;
    private Long userId;

    //for finding group
    private Long groupId;

}
