package com.edulearn.notification.service;

import com.edulearn.notification.dto.NotificationResponse;
import com.edulearn.notification.dto.SendBulkNotificationRequest;
import com.edulearn.notification.dto.SendNotificationRequest;

import java.util.List;

public interface NotificationService {

    // Send single notification to one user
    void sendNotification(SendNotificationRequest request);

    // Send same notification to multiple users
    void sendBulkNotification(SendBulkNotificationRequest request);

    // Mark one notification as read
    void markAsRead(Integer notificationId);

    // Mark all notifications as read for a user
    void markAllRead(Integer userId);

    // Get all notifications for a user
    List<NotificationResponse> getByUser(Integer userId);

    // Get unread count for notification bell badge
    int getUnreadCount(Integer userId);

    // Delete a notification
    void deleteNotification(Integer notificationId);

    // Get all notifications (admin)
    List<NotificationResponse> getAll();

    // Send email alert
    void sendEmailAlert(String toEmail, String subject, String body);
}