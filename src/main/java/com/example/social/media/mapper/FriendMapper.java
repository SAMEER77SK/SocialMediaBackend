package com.example.social.media.mapper;

import com.example.social.media.authentication.JwtUtil;
import com.example.social.media.model.Friend;
import com.example.social.media.response.FriendResponse;
import org.springframework.stereotype.Component;

@Component
public class FriendMapper {
    public FriendResponse convertFriendRequest(Friend friend) {
        if (JwtUtil.getCurrentUserId().equals(friend.getUser2().getId())){return FriendResponse.builder()
                .id(friend.getId())
                .user1Id(friend.getUser1().getId())
                .userName(friend.getUser1().getUserName())
                .bio(friend.getUser1().getBio())
                .firstName(friend.getUser1().getFirstName())
                .lastName(friend.getUser1().getLastName())
                .profilePicUrl(friend.getUser1().getProfilePicUrl())
                .status(friend.getStatus())
                .build();
        }else {
            return FriendResponse.builder()
                    .id(friend.getId())
                    .user1Id(friend.getUser2().getId())
                    .userName(friend.getUser2().getUserName())
                    .bio(friend.getUser2().getBio())
                    .firstName(friend.getUser2().getFirstName())
                    .lastName(friend.getUser2().getLastName())
                    .profilePicUrl(friend.getUser2().getProfilePicUrl())
                    .status(friend.getStatus())
                    .build();
        }

    }

    public FriendResponse convertFriend(Friend friend) {
        return FriendResponse.builder()
                .id(friend.getId())
                .user1Id(friend.getUser2().getId())
                .userName(friend.getUser2().getUserName())
                .bio(friend.getUser2().getBio())
                .firstName(friend.getUser2().getFirstName())
                .lastName(friend.getUser2().getLastName())
                .profilePicUrl(friend.getUser2().getProfilePicUrl())
                .status(friend.getStatus())
                .build();
    }

}
