package com.example.social.media.request;


import com.example.social.media.util.GroupType;
import com.example.social.media.util.JoinPolicy;
import com.example.social.media.util.PostPolicy;
import com.example.social.media.util.RequestType;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GroupRequest {
    private RequestType requestType;
    private String name;
    private String description;
    private GroupType groupType;
    private JoinPolicy joinPolicy;
    private PostPolicy postPolicy;

    private Long groupId;//for find By id , Update , Delete
}

