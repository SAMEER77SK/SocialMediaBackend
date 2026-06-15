package com.example.social.media.response;

import com.example.social.media.model.User;
import com.example.social.media.util.NotificationType;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class NotificationResponse {
    private Long id;
    private NotificationType notificationType; // Type of notification (e.g., LIKE, COMMENT, FOLLOW)
    private String text;// Notification content
    private LocalDateTime createdAt;
    private String timeAgo;

    private Long friendId;
    private UserResponse user;

    private Boolean isAccepted;

    private String message;// Success or error message

    private Long actionPerformerId;
    private String actionPerformerProfilePic;

    private Long postId;
}

