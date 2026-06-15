package com.example.social.media.factories.friend;

import com.example.social.media.model.Friend;
import com.example.social.media.redis.PostCacheService;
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
public class DeleteFriend implements FriendOperation {
    private final FriendRepository friendRepository;
    private final PostCacheService postCacheService;
    @Override
    public RequestType getRequestType() {
        return RequestType.DELETE;
    }

    @Override
    public FriendResponse perform(FriendRequest request) {
        log.info("DeleteFriend operation is being performed for request: {}", request);
        // Implementation for deleting a friend
        Friend friend = friendRepository.findById(request.getFriendId())
                .orElseThrow(() -> new RuntimeException("Friend connection not found"));

        Long user1Id = friend.getUser1().getId();
        Long user2Id = friend.getUser2().getId();

        friendRepository.delete(friend);
        log.info("Friend connection with id: {} deleted successfully", request.getFriendId());

        // Evict cached posts for both users
        postCacheService.evictPostsByUser(user1Id);
        postCacheService.evictPostsByUser(user2Id);

        return FriendResponse.builder()
                .message("Friend connection deleted successfully")
                .build();
    }
}
