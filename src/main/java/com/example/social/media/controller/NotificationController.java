package com.example.social.media.controller;

import com.example.social.media.model.Notification;
import com.example.social.media.request.PaginationRequest;
import com.example.social.media.response.NotificationResponse;
import com.example.social.media.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/notification")
@CrossOrigin(origins = "*")
public class NotificationController {
    private final NotificationService notificationService;

    @GetMapping("/get")
    public ResponseEntity<List<NotificationResponse>> getNotificationsByUser(@RequestParam(defaultValue = "0") Integer pageNumber,
                                                                             @RequestParam(defaultValue = "10") Integer pageSize,
                                                                             @RequestParam(defaultValue = "createdAt") String sortBy,
                                                                             @RequestParam(defaultValue = "desc") String sortDir
    ) {
        PaginationRequest paginationRequest = PaginationRequest.builder().pageNumber(pageNumber).sortBy(sortBy).sortDir(sortDir).pageSize(pageSize).build();
        return notificationService.getNotificationsByUser(paginationRequest);
    }
}
