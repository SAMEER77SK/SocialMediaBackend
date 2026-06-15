package com.example.social.media.factories.likes;

import com.example.social.media.authentication.JwtUtil;
import com.example.social.media.model.Likes;
import com.example.social.media.model.Notification;
import com.example.social.media.model.Post;
import com.example.social.media.model.User;
import com.example.social.media.redis.LikesCacheService;
import com.example.social.media.repository.LikeRepository;
import com.example.social.media.repository.NotificationRepository;
import com.example.social.media.repository.PostRepository;
import com.example.social.media.request.LikeRequest;
import com.example.social.media.response.LikeResponse;
import com.example.social.media.serviceImpl.FireBaseNotificationService;
import com.example.social.media.util.NotificationType;
import com.example.social.media.util.RequestType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class ToggleLikeOperation implements LikeOperation {
    private final LikeRepository likeRepository;
    private final PostRepository postRepository;
    private final NotificationRepository notificationRepository;
    private final LikesCacheService likesCacheService;
    private final FireBaseNotificationService fireBaseNotificationService;

    @Override
    public RequestType getRequestType() {
        return RequestType.CREATE;
    }

    @Override
    public LikeResponse perform(LikeRequest request) {
        log.info("Toggling like for request: {}", request);
        // Implement the logic to add a like here

        Post post = postRepository.findById(request.getPostId())
                .orElseThrow(() -> new RuntimeException("Post not found with id: " + request.getPostId()));
        User currentUser = JwtUtil.getCurrentUser();

        Optional<Likes> alreadyLiked = likeRepository.findByUserAndPost(currentUser, post);
        if (alreadyLiked.isPresent()) {
            log.info("Post id: {} already liked by user id: {}, removing like", post.getId(), currentUser.getId());
            likeRepository.delete(alreadyLiked.get());
            // Evict likes cache for the post
            likesCacheService.evictLikesFromRedis(request.getPostId());
            return LikeResponse.builder()
                    .message("unliked successfully")
                    .build();
        }else {
            log.info("Adding like for post id: {} by user id: {}", post.getId(), currentUser.getId());
            Likes like = Likes.builder()
                    .post(post)
                    .user(currentUser)
                    .build();

            likeRepository.save(like);
            log.info("Like added successfully for post id: {} by user id: {}", post.getId(), currentUser.getId());


            //creating notification for post owner about the new like
            User user = post.getUser();
            Notification notification = Notification.builder()
                    .user(user)
                    .notificationType(NotificationType.LIKE)
                    .notificationContent(currentUser.getUserName() + " liked your post" )
                    .actionPerformer(currentUser)
                    .build();
            notificationRepository.save(notification);

            if (!user.getId().equals(currentUser.getId())) {
                fireBaseNotificationService.sendToUser(
                        user.getId(),
                        "New Like ",
                        currentUser.getUserName() + " liked your post",
                        "Like",
                        String.valueOf(post.getId())
                );
            }

            //creating notification for post owner about the new like
//            User user = post.getUser();
//            Notification notification = Notification.builder()
//                    .user(user)
//                    .notificationType(NotificationType.LIKE)
//                    .notificationContent(currentUser.getUserName() + " liked your post" )
//                    .build();
//            notificationRepository.save(notification);

            // Evict likes cache for the post
            likesCacheService.evictLikesFromRedis(request.getPostId());

            return LikeResponse.builder()
                    .message("Like added successfully")
                    .build();
        }
    }
}
