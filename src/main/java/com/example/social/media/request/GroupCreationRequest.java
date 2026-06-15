package com.example.social.media.request;


import com.example.social.media.util.GroupType;
import com.example.social.media.util.JoinPolicy;
import com.example.social.media.util.PostPolicy;
import com.example.social.media.util.RequestType;
import lombok.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GroupCreationRequest {

    private String name;
    private String description;
    private GroupType groupType;
    private JoinPolicy joinPolicy;
    private PostPolicy postPolicy;
    private List<Long> userIds;
    private MultipartFile image;

}

