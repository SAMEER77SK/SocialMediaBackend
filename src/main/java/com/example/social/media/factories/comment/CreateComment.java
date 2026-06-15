package com.example.social.media.factories.comment;

import com.example.social.media.authentication.JwtUtil;
import com.example.social.media.exceptionalHandling.ResourceNotFoundException;
import com.example.social.media.model.Comment;
import com.example.social.media.model.Notification;
import com.example.social.media.model.Post;
import com.example.social.media.model.User;
import com.example.social.media.redis.CommentCacheService;
import com.example.social.media.repository.CommentRepository;
import com.example.social.media.repository.NotificationRepository;
import com.example.social.media.repository.PostRepository;
import com.example.social.media.request.CommentRequest;
import com.example.social.media.response.CommentResponse;
import com.example.social.media.serviceImpl.FireBaseNotificationService;
import com.example.social.media.util.NotificationType;
import com.example.social.media.util.RequestType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class CreateComment implements CommentOperation {

    private final CommentRepository commentRepository;
    private final PostRepository postRepository;
    private final CommentCacheService commentCacheService;
    private final FireBaseNotificationService fireBaseNotificationService;
    private final NotificationRepository notificationRepository;

    @Override
    public RequestType getRequestType() {
        return RequestType.CREATE;
    }

    @Override
    public CommentResponse perform(CommentRequest request) {
        User currentUser = JwtUtil.getCurrentUser();
        log.info("User '{}' is attempting to comment on post with ID {}", currentUser.getUserName(), request.getPost());

        // Build comment
        Comment comment = Comment.builder()
                .user(currentUser)
//                .post(post)
                .text(request.getText())
                .build();

        // Determine if it's a reply to another comment or a new comment on a post
        Post post;
        if (request.getParentId() != null) {
            Comment parentComment = commentRepository.findById(request.getParentId())
                    .orElseThrow(() -> {
                        log.warn("Parent comment not found for ID: {}", request.getParentId());
                        return new ResourceNotFoundException("Parent comment not found, invalid parent comment ID");
                    });
            post = parentComment.getPost();

            if (parentComment.getParentComment() != null) {
                log.warn("User '{}' attempted to reply to a nested comment with ID {}", currentUser.getUserName(), parentComment.getId());
                throw new RuntimeException("Replies to nested comments are not allowed");
            }

            comment.setParentComment(parentComment);
        } else {
            post = postRepository.findById(request.getPost())
                    .orElseThrow(() -> {
                        log.warn("Post not found for ID: {}", request.getPost());
                        return new RuntimeException("Post not found, invalid post ID");
                    });
        }
        comment.setPost(post);


        // Log the received comment text (trimmed for safety)
        if (request.getText() == null || request.getText().trim().isEmpty()) {
            log.warn("User '{}' tried to post an empty comment on post ID {}", currentUser.getUserName(), post.getId());
        } else {
            log.debug("Comment text received: {}", request.getText().trim());
        }


        // Save the comment
        commentRepository.save(comment);
        log.info("Comment-> '{}' successfully created by user '{}' on post ID {}", request.getText(), currentUser.getUserName(), post.getId());
        User postOwner = post.getUser();
        if (!postOwner.getId().equals(currentUser.getId())) {
            // (Optional) Save DB notification
            Notification notification = Notification.builder()
                    .user(postOwner)
                    .notificationType(NotificationType.COMMENT)
                    .notificationContent(currentUser.getUserName() + " commented on your post")
                    .post(post)
                    .actionPerformer(currentUser)
                    .build();
            notificationRepository.save(notification);
// trigger notification through FCM
            try {
                fireBaseNotificationService.sendToUser(
                        postOwner.getId(),
                        "New Comment",
                        currentUser.getUserName() + " commented on your post",
                        "Comment",
                        String.valueOf(post.getId())
                );
            } catch (Exception e) {
                log.error("Failed to send FCM notification", e);
            }
        }

            if (request.getParentId() != null) {
                commentCacheService.evictCommentFromRedis(comment.getPost().getId());
                commentCacheService.evictRepliesFromRedis(request.getParentId());
                log.info("This comment is a reply to comment ID {}", request.getParentId());
            } else {
                commentCacheService.evictCommentFromRedis(comment.getPost().getId());
            }

            return CommentResponse.builder()
                    .message("Comment created successfully")
                    .text(comment.getText())
                    .id(comment.getId())
                    .userName(currentUser.getUserName())
                    .build();
        }

}