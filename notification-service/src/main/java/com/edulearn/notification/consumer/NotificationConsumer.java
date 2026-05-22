package com.edulearn.notification.consumer;

import com.edulearn.notification.client.AuthClient;
import com.edulearn.notification.config.RabbitMQConfig;
import com.edulearn.notification.dto.SendBulkNotificationRequest;
import com.edulearn.notification.dto.SendNotificationRequest;
import com.edulearn.notification.dto.UserProfileResponse;
import com.edulearn.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Slf4j
public class NotificationConsumer {

    private final NotificationService notificationService;
    private final AuthClient authClient;

    @RabbitListener(queues = RabbitMQConfig.NOTIFICATION_QUEUE)
    public void consumeNotification(SendNotificationRequest request) {
        log.info("Received notification request from RabbitMQ: {}", request);
        try {
            if (request.getUserId() != null && request.getUserId() == -1) {
                log.info("Handling BROADCAST notification for all users");
                List<UserProfileResponse> users = authClient.getAllUsers();
                sendBulk(users, request);
            } else if (request.getUserId() != null && request.getUserId() == -2) {
                log.info("Handling BROADCAST notification for all ADMINS");
                List<UserProfileResponse> admins = authClient.getUsersByRole("ADMIN");
                log.info("Found {} admins to notify for approval", admins != null ? admins.size() : 0);
                if (admins != null && !admins.isEmpty()) {
                    sendBulk(admins, request);
                } else {
                    log.warn("ABORTING: No admins found in the system to receive approval request!");
                }
            } else {
                notificationService.sendNotification(request);
            }
            log.info("Notification processed successfully");
        } catch (Exception e) {
            log.error("Error processing notification from RabbitMQ: {}", e.getMessage());
        }
    }

    private void sendBulk(List<UserProfileResponse> users, SendNotificationRequest request) {
        List<Integer> userIds = users.stream()
                .map(UserProfileResponse::getUserId)
                .collect(Collectors.toList());
        
        SendBulkNotificationRequest bulkRequest = new SendBulkNotificationRequest();
        bulkRequest.setUserIds(userIds);
        bulkRequest.setTitle(request.getTitle());
        bulkRequest.setMessage(request.getMessage());
        bulkRequest.setType(request.getType());
        bulkRequest.setRelatedEntityId(request.getRelatedEntityId());
        bulkRequest.setRelatedEntityType(request.getRelatedEntityType());
        
        notificationService.sendBulkNotification(bulkRequest);
    }
}
