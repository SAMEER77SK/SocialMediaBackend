package com.example.social.media.response;


import lombok.*;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@RequiredArgsConstructor
@Builder
public class GroupAllMsgResponse {

    private List<GroupMessageResponse> messages;

}
