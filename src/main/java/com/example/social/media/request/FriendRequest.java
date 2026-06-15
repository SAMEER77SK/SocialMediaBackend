package com.example.social.media.request;

import com.example.social.media.util.RequestType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FriendRequest {
    private RequestType requestType; // This will be used in factory to determine which operation to perform

    private Long friendId; // this will be used for update, delete and fetch in factory

    private Long user2Id;// The user who received the friend request
}
