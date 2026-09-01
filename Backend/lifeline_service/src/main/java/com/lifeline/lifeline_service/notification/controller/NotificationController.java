package com.lifeline.lifeline_service.notification.controller;

import com.lifeline.lifeline_service.common.security.SecurityUtils;
import com.lifeline.lifeline_service.notification.dto.NotificationResponse;
import com.lifeline.lifeline_service.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping("/me")
    public ResponseEntity<Page<NotificationResponse>> getMyNotifications(
            @PageableDefault(size = 20) Pageable pageable
    ) {
        Long userId = SecurityUtils.currentUserId();
        Page<NotificationResponse> response = notificationService.getMyNotifications(userId, pageable);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}/read")
    public ResponseEntity<NotificationResponse> markAsRead(
            @PathVariable("id") String notificationId
    ) {
        Long userId = SecurityUtils.currentUserId();
        NotificationResponse response = notificationService.markAsRead(userId, notificationId);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/me/read-all")
    public ResponseEntity<Map<String, Object>> markAllAsRead() {
        Long userId = SecurityUtils.currentUserId();
        int count = notificationService.markAllAsRead(userId);
        return ResponseEntity.ok(Map.of("markedReadCount", count, "success", true));
    }

    @GetMapping("/me/unread-count")
    public ResponseEntity<Map<String, Object>> getUnreadCount() {
        Long userId = SecurityUtils.currentUserId();
        long count = notificationService.getUnreadCount(userId);
        return ResponseEntity.ok(Map.of("unreadCount", count));
    }
}
