package com.example.social.media.service;

import com.example.social.media.model.Notification;
import com.example.social.media.request.PaginationRequest;
import com.example.social.media.response.NotificationResponse;
import org.springframework.http.ResponseEntity;

import java.util.List;

public interface NotificationService {
    ResponseEntity<List<NotificationResponse>> getNotificationsByUser(PaginationRequest paginationRequest);
}
