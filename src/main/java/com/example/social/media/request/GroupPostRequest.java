package com.example.social.media.request;

import com.example.social.media.util.RequestType;
import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GroupPostRequest {
    private RequestType requestType;
    // for create
    private Long groupId;
    private Long postId;

    // for accept and reject
    private Long groupPostId;

    // for single and Multiple Share
    private List<Long> groupIds;





}
