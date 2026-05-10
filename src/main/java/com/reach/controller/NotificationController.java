package com.reach.controller;

import com.reach.dto.response.ApiResponse;
import com.reach.entity.Notification;
import com.reach.entity.User;
import com.reach.repository.UserRepository;
import com.reach.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;
    private final UserRepository userRepository;

    // ── Get all notifications for logged-in user ──────────
    @GetMapping
    public ResponseEntity<ApiResponse<List<Notification>>> getMyNotifications(
            @AuthenticationPrincipal UserDetails userDetails) {

        User user = getAuthenticatedUser(userDetails);
        List<Notification> notifications = notificationService
                .getUserNotifications(user.getId());

        return ResponseEntity.ok(ApiResponse.success(
                "Notifications retrieved", notifications));
    }

    // ── Mark a notification as read ───────────────────────
    @PutMapping("/{id}/read")
    public ResponseEntity<ApiResponse<Notification>> markAsRead(
            @PathVariable Long id) {

        Notification notification = notificationService.markAsRead(id);
        return ResponseEntity.ok(ApiResponse.success(
                "Notification marked as read", notification));
    }

    // ── Get unread count ──────────────────────────────────
    @GetMapping("/unread-count")
    public ResponseEntity<ApiResponse<Map<String, Long>>> getUnreadCount(
            @AuthenticationPrincipal UserDetails userDetails) {

        User user = getAuthenticatedUser(userDetails);
        long count = notificationService.countUnread(user.getId());

        return ResponseEntity.ok(ApiResponse.success(
                "Unread count retrieved", Map.of("unreadCount", count)));
    }

    // ── Helper ────────────────────────────────────────────
    private User getAuthenticatedUser(UserDetails userDetails) {
        return userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Authenticated user not found"));
    }
}