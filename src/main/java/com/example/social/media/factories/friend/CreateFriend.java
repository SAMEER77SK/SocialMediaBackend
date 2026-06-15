package com.example.social.media.factories.friend;

import com.example.social.media.authentication.JwtUtil;
import com.example.social.media.exceptionalHandling.BadFriendRequestException;
import com.example.social.media.model.Friend;
import com.example.social.media.model.Notification;
import com.example.social.media.model.User;
import com.example.social.media.repository.FriendRepository;
import com.example.social.media.repository.NotificationRepository;
import com.example.social.media.repository.UserRepository;
import com.example.social.media.request.FriendRequest;
import com.example.social.media.response.FriendResponse;
import com.example.social.media.serviceImpl.FireBaseNotificationService;
import com.example.social.media.util.NotificationType;
import com.example.social.media.util.RequestType;
import com.example.social.media.util.Status;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class CreateFriend implements FriendOperation {
    private final UserRepository userRepository;
    private final FriendRepository friendRepository;
    private final NotificationRepository notificationRepository;
    private final FireBaseNotificationService fireBaseNotificationService;
    @Override
    public RequestType getRequestType() {
        return RequestType.CREATE;
    }

    @Override
    public FriendResponse perform(FriendRequest request) {
        User currentUser = JwtUtil.getCurrentUser();
        if (currentUser == null) {
            log.error("Unauthorized: No current user found in context");
            throw new RuntimeException("Unauthorized");
        }
        log.info("Creating friend connection between userId: {} and friendId: {}", currentUser.getId(), request.getUser2Id());

        // Here you would add the logic to create a friend connection in the database

        User user = userRepository.findById(request.getUser2Id()).orElseThrow(() -> new RuntimeException("Friend user not found"));
        if (currentUser.equals(user)) {
            throw new BadFriendRequestException("You cannot add yourself as a friend");
        }

        boolean exists = friendRepository.existsByUser1AndUser2(currentUser, user)
                || friendRepository.existsByUser1AndUser2(user, currentUser);

        if (exists) {
            throw new BadFriendRequestException("Friend request already exists between these users.");
        }


        Friend friend = Friend.builder()
                .user1(currentUser)
                .user2(user)
                .status(Status.PENDING)
                .build();

        friendRepository.save(friend);

        //creating notification for user2 about the friend request
        Notification notification = Notification.builder()
                .user(user)
                .notificationType(NotificationType.FRIEND_REQUEST)
                .notificationContent("You have a new friend request from " + currentUser.getUserName())
                .friend(friend)
                .isAccepted(false)
                .build();
        notificationRepository.save(notification);
// Sending push Notification
        fireBaseNotificationService.sendToUser(user.getId(),
                "New Friend Request", currentUser.getUserName() + "Send you a friend requesst",
        "Friend Request",String.valueOf(friend.getId()));

        return FriendResponse.builder().message("Friend request sent Succesfully").build();


//        // For demonstration, we will just return a success message
//        return FriendResponse.builder()
//                .message("Friend connection between " +currentUser.getUserName()+ " and " +user.getUserName()+ " created successfully")
//                .build();
    }
}
