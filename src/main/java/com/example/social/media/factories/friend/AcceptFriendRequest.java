package com.example.social.media.factories.friend;

import com.example.social.media.model.Friend;
import com.example.social.media.model.Notification;
import com.example.social.media.redis.PostCacheService;
import com.example.social.media.repository.FriendRepository;
import com.example.social.media.repository.NotificationRepository;
import com.example.social.media.request.FriendRequest;
import com.example.social.media.response.FriendResponse;
import com.example.social.media.serviceImpl.FireBaseNotificationService;
import com.example.social.media.util.NotificationType;
import com.example.social.media.util.RequestType;
import com.example.social.media.util.Status;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class AcceptFriendRequest implements FriendOperation {
    private final FriendRepository friendRepository;
    private final NotificationRepository notificationRepository;
    private final PostCacheService postCacheService;
    private final FireBaseNotificationService fireBaseNotificationService;
    @Override
    public RequestType getRequestType() {
        return RequestType.ACCEPT;
    }

    @Override
    public FriendResponse perform(FriendRequest request) {

        Friend friend = friendRepository.findById(request.getFriendId()).orElseThrow(() -> {
            log.error("Friend request not found for id: {}", request.getFriendId());
            return new RuntimeException("Friend request not found");
        });
        friend.setStatus(Status.FRIEND);
        friendRepository.save(friend);
        log.info("Friend request accepted for id: {}", request.getFriendId());

        Long user1Id = friend.getUser1().getId();
        Long user2Id = friend.getUser2().getId();

        // Evict cached posts for both users
        postCacheService.evictPostsByUser(user1Id);
        postCacheService.evictPostsByUser(user2Id);

        //creating notification for user1 about the friend request acceptance

        Notification notification = Notification.builder()
                .user(friend.getUser1())
                .notificationType(NotificationType.FRIEND_REQUEST_ACCEPTED)
                .notificationContent("Your friend request has been accepted by " + friend.getUser2().getUserName())
                .build();
        notificationRepository.save(notification);

        Notification friendRequestNotification = notificationRepository.findByFriendAndNotificationType(friend, NotificationType.FRIEND_REQUEST).orElseThrow(()->new RuntimeException("notification not found"));
        friendRequestNotification.setIsAccepted(true);
        notificationRepository.save(friendRequestNotification);

        fireBaseNotificationService.sendToUser(user1Id,"Friend Request Accepted",
        friend.getUser2().getUserName()+ "Accepted your friend Request",
                "Friend Request Accepted",
                String.valueOf(friend.getId()));



//        friendRepository.findById(request.getId()).ifPresent(friend -> {
//            friend.setStatus(Status.FRIEND);
//            friendRepository.save(friend);
//            log.info("Friend request accepted for id: {}", request.getId());
//        });

        return FriendResponse.builder()
                .message("Friend request accepted successfully")
                .build();
    }
}
