package com.example.social.media.response;


import com.example.social.media.util.GroupType;
import com.example.social.media.util.JoinPolicy;
import com.example.social.media.util.PostPolicy;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@Builder
@RequiredArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)

public class GroupResponse {

    private Long id;
    private String name;
    private String description;
    private GroupType groupType;
    private JoinPolicy joinPolicy;
    private PostPolicy postPolicy;
    private LocalDateTime createdAt;
    private String image;

    private List<GroupResponse> groupList;

}

