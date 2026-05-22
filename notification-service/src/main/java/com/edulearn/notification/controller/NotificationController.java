package com.edulearn.notification.controller;

import com.edulearn.notification.dto.EmailRequest;
import com.edulearn.notification.dto.NotificationResponse;
import com.edulearn.notification.dto.SendBulkNotificationRequest;
import com.edulearn.notification.dto.SendNotificationRequest;
import com.edulearn.notification.service.NotificationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/v1/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    // POST /v1/notifications/send
    @PostMapping("/send")
    public ResponseEntity<Map<String, String>> send(
            @Valid @RequestBody SendNotificationRequest request) {
        notificationService.sendNotification(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("message",
                        "Notification sent successfully"));
    }

    // POST /v1/notifications/send-bulk
    @PostMapping("/send-bulk")
    public ResponseEntity<Map<String, String>> sendBulk(
            @Valid @RequestBody SendBulkNotificationRequest request) {
        notificationService.sendBulkNotification(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("message",
                        "Bulk notifications sent successfully"));
    }

    // POST /v1/notifications/send-email
    @PostMapping("/send-email")
    public ResponseEntity<Map<String, String>> sendEmail(
            @Valid @RequestBody EmailRequest request) {
        notificationService.sendEmailAlert(request.getToEmail(), request.getSubject(), request.getBody());
        return ResponseEntity.ok(Map.of("message", "Email sent successfully"));
    }

    // GET /v1/notifications/user/{userId}
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<NotificationResponse>> getByUser(
            @PathVariable Integer userId) {
        return ResponseEntity.ok(
                notificationService.getByUser(userId));
    }

    // GET /v1/notifications/all
    @GetMapping("/all")
    public ResponseEntity<List<NotificationResponse>> getAll() {
        return ResponseEntity.ok(notificationService.getAll());
    }

    // GET /v1/notifications/user/{userId}/unread-count
    @GetMapping("/user/{userId}/unread-count")
    public ResponseEntity<Map<String, Integer>> getUnreadCount(
            @PathVariable Integer userId) {
        return ResponseEntity.ok(Map.of(
                "unreadCount",
                notificationService.getUnreadCount(userId)));
    }

    // PUT /v1/notifications/{notificationId}/read
    @PutMapping("/{notificationId}/read")
    public ResponseEntity<Map<String, String>> markAsRead(
            @PathVariable Integer notificationId) {
        notificationService.markAsRead(notificationId);
        return ResponseEntity.ok(
                Map.of("message", "Notification marked as read"));
    }

    // PUT /v1/notifications/user/{userId}/read-all
    @PutMapping("/user/{userId}/read-all")
    public ResponseEntity<Map<String, String>> markAllRead(
            @PathVariable Integer userId) {
        notificationService.markAllRead(userId);
        return ResponseEntity.ok(
                Map.of("message",
                        "All notifications marked as read"));
    }

    // DELETE /v1/notifications/{notificationId}
    @DeleteMapping("/{notificationId}")
    public ResponseEntity<Map<String, String>> delete(
            @PathVariable Integer notificationId) {
        notificationService.deleteNotification(notificationId);
        return ResponseEntity.ok(
                Map.of("message",
                        "Notification deleted successfully"));
    }
}