package com.edulearn.notification.mapper;

import com.edulearn.notification.dto.NotificationResponse;
import com.edulearn.notification.dto.SendNotificationRequest;
import com.edulearn.notification.entity.Notification;
import org.springframework.stereotype.Component;

@Component
public class NotificationMapper {

    // ── SendNotificationRequest → Notification Entity ─────────
    public Notification toEntity(SendNotificationRequest request) {
        return Notification.builder()
                .userId(request.getUserId())
                .type(request.getType())
                .title(request.getTitle())
                .message(request.getMessage())
                .isRead(false)
                .relatedEntityId(request.getRelatedEntityId())
                .relatedEntityType(request.getRelatedEntityType())
                .build();
    }

    // ── Notification Entity → NotificationResponse ────────────
    public NotificationResponse toResponse(Notification notification) {
        return NotificationResponse.builder()
                .notificationId(notification.getNotificationId())
                .userId(notification.getUserId())
                .type(notification.getType())
                .title(notification.getTitle())
                .message(notification.getMessage())
                .isRead(notification.getIsRead())
                .createdAt(notification.getCreatedAt())
                .relatedEntityId(notification.getRelatedEntityId())
                .relatedEntityType(notification.getRelatedEntityType())
                .build();
    }
}