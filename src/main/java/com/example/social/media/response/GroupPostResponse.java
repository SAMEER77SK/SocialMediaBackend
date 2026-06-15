package com.example.social.media.response;
import com.example.social.media.util.Status;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@RequiredArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class GroupPostResponse {

    private Long userId;
    private String userName;
    private String profilePicture;
    private Long groupId;
    private PostResponse post;

    private LocalDateTime sentAt;

    private Status status;

    private String message;

    private List<GroupPostResponse> posts;

}
