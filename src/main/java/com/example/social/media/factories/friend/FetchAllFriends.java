package com.example.social.media.factories.friend;

import com.example.social.media.authentication.JwtUtil;
import com.example.social.media.mapper.FriendMapper;
import com.example.social.media.model.Friend;
import com.example.social.media.repository.FriendRepository;
import com.example.social.media.request.FriendRequest;
import com.example.social.media.response.FriendResponse;
import com.example.social.media.util.RequestType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class FetchAllFriends implements FriendOperation {
    private final FriendRepository friendRepository;
    private final FriendMapper friendMapper;


    @Override
    public RequestType getRequestType() {
        return RequestType.FETCH_ALL_FRIENDS;
    }

    @Override
    public FriendResponse perform(FriendRequest request) {
        // Implementation for fetching all friends would go here
        log.info("Fetching all friends - method not yet implemented");
        List<Friend> friends = friendRepository.findFriendsByUserId(JwtUtil.getCurrentUserId());
        return FriendResponse.builder()
                .friendResponses(friends.stream().map(friendMapper::convertFriendRequest).toList())
                .message("all friends fetched successfully")
                .build();
    }

}
