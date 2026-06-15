package com.example.social.media.serviceImpl;

import com.example.social.media.authentication.JwtUtil;
import com.example.social.media.mapper.NotificationMapper;
import com.example.social.media.model.Notification;
import com.example.social.media.repository.NotificationRepository;
import com.example.social.media.request.PaginationRequest;
import com.example.social.media.response.NotificationResponse;
import com.example.social.media.service.NotificationService;
import com.example.social.media.validations.Validations;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {
    private final NotificationRepository notificationRepository;
    private final NotificationMapper notificationMapper;
    private final Validations validations;

    @Override
    public ResponseEntity<List<NotificationResponse>> getNotificationsByUser(PaginationRequest paginationRequest) {

        Pageable pageable = validations.createPageable(paginationRequest);

        log.info("Fetching notifications for user: {}", JwtUtil.getCurrentUser().getUserName());
        Page<Notification> page = notificationRepository.findByUser(JwtUtil.getCurrentUser(),pageable);
        List<Notification> notifications = page.getContent();
        log.info("Fetched {} notifications for user: {}", notifications.size(), JwtUtil.getCurrentUser().getUserName());
        return ResponseEntity.ok(notifications.stream().map(notificationMapper::convert).toList());
    }
}
