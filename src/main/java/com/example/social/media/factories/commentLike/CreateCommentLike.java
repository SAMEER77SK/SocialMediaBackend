package com.example.social.media.factories.commentLike;

import com.example.social.media.authentication.JwtUtil;
import com.example.social.media.mapper.CommentLikeMapper;
import com.example.social.media.model.CommentLike;
import com.example.social.media.model.Notification;
import com.example.social.media.model.User;
import com.example.social.media.redis.CommentCacheService;
import com.example.social.media.redis.CommentLikeCacheService;
import com.example.social.media.repository.CommentLikeRepository;
import com.example.social.media.repository.NotificationRepository;
import com.example.social.media.request.CommentLikeRequest;
import com.example.social.media.response.CommentLikeResponse;
import com.example.social.media.util.NotificationType;
import com.example.social.media.util.RequestType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class CreateCommentLike implements CommentLikeOperation{
    private final CommentLikeMapper commentLikeMapper;
    private final CommentLikeRepository commentLikeRepository;
    private final CommentLikeCacheService commentLikeCacheService;
    private final CommentCacheService commentCacheService;
    private final NotificationRepository notificationRepository;


    @Override
    public RequestType getRequestType() {
        return RequestType.CREATE;
    }

    @Override
    public CommentLikeResponse perform(CommentLikeRequest request) {
        User currentUser = JwtUtil.getCurrentUser();

        Optional<CommentLike> like = commentLikeRepository.findByComment_IdAndUser_Id(request.getCommentId(), currentUser.getId());

        if (like.isPresent())  {
        log.info("User '{}' already liked comment with ID {}, unliking now", currentUser.getUserName(), request.getCommentId());
            commentLikeRepository.delete(like.get());
            log.info("User '{}' unliked comment with ID {}", currentUser.getUserName(), request.getCommentId());
            if (like.get().getComment().getParentComment()!=null){
                commentCacheService.evictRepliesFromRedis(like.get().getComment().getParentComment().getId());
            }else {
                commentCacheService.evictCommentFromRedis(like.get().getComment().getId());
            }
            commentLikeCacheService.evictCommentLikesFromRedis(request.getCommentId());
            return CommentLikeResponse.builder()
                    .message("Comment unliked successfully by user: " + currentUser.getUserName())
                    .build();
        }else {
            CommentLike commentLike = commentLikeMapper.convertToEntity(request);
            commentLikeRepository.save(commentLike);
            log.info("User '{}' liked comment with ID {}", commentLike.getUser().getUserName(), commentLike.getComment().getId());


            User commentOwner = commentLike.getComment().getUser();

            if (!commentOwner.getId().equals(currentUser.getId())) {

                Notification notification = Notification.builder()
                        .user(commentOwner)
                        .notificationType(NotificationType.LIKE)
                        .notificationContent(currentUser.getUserName() + " liked your comment")
                        .actionPerformer(currentUser)
                        .build();

                notificationRepository.save(notification);
            }
            commentLikeCacheService.evictCommentLikesFromRedis(request.getCommentId());
            if (commentLike.getComment().getParentComment()!=null){
                commentCacheService.evictRepliesFromRedis(commentLike.getComment().getParentComment().getId());
            }else {
                commentCacheService.evictCommentFromRedis(commentLike.getComment().getId());
            }
            return CommentLikeResponse.builder()
                    .message("Comment liked successfully by user: " + commentLike.getUser().getUserName())
                    .build();
        }
        }
}
