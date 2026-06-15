package com.example.social.media.factories.friend;

import com.example.social.media.authentication.JwtUtil;
import com.example.social.media.mapper.FriendMapper;
import com.example.social.media.repository.FriendRepository;
import com.example.social.media.request.FriendRequest;
import com.example.social.media.response.FriendResponse;
import com.example.social.media.util.RequestType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class FetchAllFriendRequests implements FriendOperation {
    private final FriendRepository friendRepository;
    private final FriendMapper friendMapper;
    @Override
    public RequestType getRequestType() {
        return RequestType.FETCH_ALL_FRIEND_REQUESTS;
    }

    @Override
    public FriendResponse perform(FriendRequest request) {

        log.info("Fetching all friend requests");
        var friends = friendRepository.findPendingByUser2Id(JwtUtil.getCurrentUserId());

        log.info("Total friend requests found: {}", friends.size());
        return FriendResponse.builder()
                .message("All Friend Requests fetched successfully")
                .friendResponses(friends.stream().map(friendMapper::convertFriendRequest).toList())
                .build();
    }
}
