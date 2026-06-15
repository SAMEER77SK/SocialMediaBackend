package com.example.social.media.response;


import com.example.social.media.util.Role;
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
public class GroupMemberResponse {
    private Long memberId;
    private Long userId;
    private String userName;
    private Role role;
    private Status status;
    private LocalDateTime joinedAt;
    private String profilePicture;

    private List<GroupMemberResponse> allGroupMembers;
    private Long members;
}
