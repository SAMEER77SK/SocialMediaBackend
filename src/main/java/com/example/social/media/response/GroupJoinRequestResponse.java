package com.example.social.media.response;


import com.example.social.media.util.Status;
import lombok.*;

@Getter
@Setter
@RequiredArgsConstructor
@AllArgsConstructor
@Builder
public class GroupJoinRequestResponse {

    private String message;
    private Status status;

}
