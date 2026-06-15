package com.example.social.media.mapper;

import com.example.social.media.model.Notification;
import com.example.social.media.response.NotificationResponse;
import com.example.social.media.util.DateTimeFormatterUtil;
import lombok.RequiredArgsConstructor;
import org.checkerframework.checker.units.qual.N;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@RequiredArgsConstructor
@Component
public class NotificationMapper {
    private final UserMapper userMapper;
    public NotificationResponse convert(Notification notification){
        NotificationResponse response = NotificationResponse.builder()
                .id(notification.getId())
                .notificationType(notification.getNotificationType())
                .text(notification.getNotificationContent())
                .createdAt(notification.getCreatedAt())
                .timeAgo(DateTimeFormatterUtil.formatForFrontend(notification.getCreatedAt()))
//                .user(notification.getFriend().getUser1())
                .build();

        if (notification.getPost() != null) {
            response.setPostId(notification.getPost().getId());
        }
        if (notification.getFriend()!=null) {
            response.setFriendId(notification.getFriend().getId());
            response.setUser(userMapper.convert(notification.getFriend().getUser1()));
            response.setIsAccepted(notification.getIsAccepted());
        }
        if (notification.getActionPerformer()!= null){
            response.setActionPerformerId(notification
                    .getActionPerformer().getId());
            response.setActionPerformerProfilePic(notification
                    .getActionPerformer().getProfilePicUrl());
        }
        return response;
    }
}


