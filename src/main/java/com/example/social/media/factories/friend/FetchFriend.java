package com.example.social.media.factories.friend;

import com.example.social.media.mapper.FriendMapper;
import com.example.social.media.model.Friend;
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
public class FetchFriend implements FriendOperation{

    private final FriendRepository friendRepository;
    private final FriendMapper friendMapper;

    @Override
    public RequestType getRequestType() {
        return RequestType.FETCH;
    }

    @Override
    public FriendResponse perform(FriendRequest request) {
        Friend friend = friendRepository.findById(request.getFriendId()).orElseThrow(() -> {
            log.error("Friend with ID {} not found", request.getFriendId());
            return new RuntimeException("Friend not found");
        });
        return friendMapper.convertFriendRequest(friend);
    }
}
