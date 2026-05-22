package com.edulearn.notification.serviceimpl;

import com.edulearn.notification.dto.NotificationResponse;
import com.edulearn.notification.dto.SendBulkNotificationRequest;
import com.edulearn.notification.dto.SendNotificationRequest;
import com.edulearn.notification.entity.Notification;
import com.edulearn.notification.mapper.NotificationMapper;
import com.edulearn.notification.repository.NotificationRepository;
import com.edulearn.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;
    private final NotificationMapper     notificationMapper;
    private final JavaMailSender         emailSender;
    private final com.edulearn.notification.client.AuthClient authClient;
    private final com.edulearn.notification.client.CourseClient courseClient;

    @Value("${spring.mail.username}")
    private String fromEmail;

    // ─── SEND NOTIFICATION ───────────────────────────────────
    @Override
    public void sendNotification(SendNotificationRequest request) {
        log.info(">>>> [NOTIFICATION SERVICE] Processing request: UserID={}, Type={}, Title={} <<<<", 
                request.getUserId(), request.getType(), request.getTitle());
        
        Notification notification = notificationMapper.toEntity(request);
        notificationRepository.save(notification);
        log.info("Notification saved to DB. ID: {}", notification.getNotificationId());

        // Automatic email alert for critical types
        String type = request.getType() != null ? request.getType().toUpperCase().trim() : "";
        
        if ("ENROLLMENT".equals(type) || "PAYMENT".equals(type)) {
            try {
                log.info("Attempting to trigger email for type: {} to userId: {}", type, request.getUserId());
                
                com.edulearn.notification.dto.UserProfileResponse user = null;
                try {
                    user = authClient.getProfile(request.getUserId());
                } catch (Exception e) {
                    log.error("CRITICAL: Failed to fetch user profile for userId {}: {}", request.getUserId(), e.getMessage());
                }
                
                if (user != null && user.getEmail() != null && !user.getEmail().isBlank()) {
                    String recipientEmail = user.getEmail().trim();
                    String userName = (user.getFullName() != null) ? user.getFullName() : "Learner";
                    String subject = request.getTitle();
                    StringBuilder body = new StringBuilder();
                    
                    String courseTitle = "Course";
                    if (request.getRelatedEntityId() != null) {
                        try {
                            log.info("Fetching course details for ID: {}", request.getRelatedEntityId());
                            com.edulearn.notification.dto.CourseResponse course = courseClient.getCourseById(request.getRelatedEntityId());
                            if (course != null && course.getTitle() != null) {
                                courseTitle = course.getTitle();
                            }
                        } catch (Exception e) {
                            log.warn("Non-critical: Could not fetch course title for ID {}: {}", request.getRelatedEntityId(), e.getMessage());
                        }
                    }

                    body.append("Dear ").append(userName).append(",\n\n");
                    
                    if ("PAYMENT".equals(type)) {
                        body.append("--- PAYMENT RECEIPT ---\n");
                        body.append("Course: ").append(courseTitle).append("\n");
                        body.append("Description: ").append(request.getMessage()).append("\n");
                        body.append("Date: ").append(java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm"))).append("\n");
                        body.append("Status: SUCCESS\n");
                        body.append("-----------------------\n\n");
                        body.append("Thank you for choosing EduLearn. Your payment for '").append(courseTitle).append("' has been processed successfully.");
                    } else if ("ENROLLMENT".equals(type)) {
                        body.append("You have successfully enrolled in: ").append(courseTitle).append("\n\n");
                        body.append(request.getMessage() != null ? request.getMessage() : "Welcome to your new learning journey!").append("\n\n");
                        body.append("You can now access your course content from your dashboard.");
                    } else {
                        body.append(request.getMessage()).append("\n\n");
                    }
                    
                    body.append("\n\nBest Regards,\nEduLearn Team");
                    
                    log.info("READY TO SEND: Email to {} with subject: {}", recipientEmail, subject);
                    sendEmailAlert(recipientEmail, subject, body.toString());
                } else {
                    log.error("ABORTED: No valid email found for userId {}. Profile retrieved: {}", request.getUserId(), user);
                }
            } catch (Exception e) {
                log.error("GENERAL EMAIL TRIGGER FAILURE: {}", e.getMessage(), e);
            }
        }
    }

    // ─── SEND BULK NOTIFICATION ──────────────────────────────
    // Sends same notification to a list of users
    @Override
    public void sendBulkNotification(SendBulkNotificationRequest request) {
        if (!hasRecipients(request)) {
            log.info(">>>> [NOTIFICATION SERVICE] Skipping bulk notification: No users specified <<<<");
            return;
        }

        log.info(">>>> [NOTIFICATION SERVICE] Processing bulk notification for {} users | Type={} <<<<",
                request.getUserIds().size(), request.getType());

        notificationRepository.saveAll(buildBulkNotifications(request));
        log.info("Bulk notifications saved to DB.");

        sendApprovalEmailsIfNeeded(request);
    }

    private boolean hasRecipients(SendBulkNotificationRequest request) {
        return request.getUserIds() != null && !request.getUserIds().isEmpty();
    }

    private List<Notification> buildBulkNotifications(SendBulkNotificationRequest request) {
        return request.getUserIds().stream()
                .map(userId -> Notification.builder()
                        .userId(userId)
                        .type(request.getType())
                        .title(request.getTitle())
                        .message(request.getMessage())
                        .isRead(false)
                        .relatedEntityId(request.getRelatedEntityId())
                        .relatedEntityType(request.getRelatedEntityType())
                        .build())
                .collect(Collectors.toList());
    }

    private void sendApprovalEmailsIfNeeded(SendBulkNotificationRequest request) {
        if (!"APPROVAL".equalsIgnoreCase(request.getType())) {
            return;
        }

        log.info("Triggering emails for bulk APPROVAL notification...");
        for (Integer userId : request.getUserIds()) {
            sendApprovalEmail(userId, request);
        }
    }

    private void sendApprovalEmail(Integer userId, SendBulkNotificationRequest request) {
        try {
            com.edulearn.notification.dto.UserProfileResponse user = authClient.getProfile(userId);
            if (!hasEmail(user)) {
                return;
            }

            sendEmailAlert(user.getEmail(), request.getTitle(), buildApprovalEmailBody(request, user));
        } catch (Exception e) {
            log.error("Failed to send bulk email to userId {}: {}", userId, e.getMessage());
        }
    }

    private boolean hasEmail(com.edulearn.notification.dto.UserProfileResponse user) {
        return user != null && user.getEmail() != null && !user.getEmail().isBlank();
    }

    private String buildApprovalEmailBody(SendBulkNotificationRequest request,
                                          com.edulearn.notification.dto.UserProfileResponse user) {
        String recipientName = user.getFullName() != null ? user.getFullName() : "Admin";
        return "Dear " + recipientName + ",\n\n"
                + request.getMessage() + "\n\n"
                + "Please log in to the admin dashboard to review and approve this course.\n\n"
                + "Best Regards,\nEduLearn Platform";
    }

    // ─── MARK AS READ ────────────────────────────────────────
    @Override
    @Transactional
    public void markAsRead(Integer notificationId) {
        Notification notification = findOrThrow(notificationId);
        notification.setIsRead(true);
        notificationRepository.save(notification);
        log.info("Notification {} marked as read", notificationId);
    }

    // ─── MARK ALL READ ───────────────────────────────────────
    @Override
    @Transactional
    public void markAllRead(Integer userId) {
        List<Notification> unread = notificationRepository
                .findByUserIdAndIsRead(userId, false);
        unread.forEach(n -> n.setIsRead(true));
        notificationRepository.saveAll(unread);
        log.info("All notifications marked read for userId: {}", userId);
    }

    // ─── GET BY USER ─────────────────────────────────────────
    @Override
    public List<NotificationResponse> getByUser(Integer userId) {
        return notificationRepository.findByUserId(userId)
                .stream()
                .map(notificationMapper::toResponse)
                .collect(Collectors.toList());
    }

    // ─── GET UNREAD COUNT ────────────────────────────────────
    // Used for the notification bell badge in the UI
    @Override
    public int getUnreadCount(Integer userId) {
        return notificationRepository
                .countByUserIdAndIsRead(userId, false);
    }

    // ─── DELETE NOTIFICATION ─────────────────────────────────
    @Override
    public void deleteNotification(Integer notificationId) {
        findOrThrow(notificationId);
        notificationRepository.deleteByNotificationId(notificationId);
        log.info("Notification {} deleted", notificationId);
    }

    // ─── GET ALL (Admin) ─────────────────────────────────────
    @Override
    public List<NotificationResponse> getAll() {
        return notificationRepository.findAll()
                .stream()
                .map(notificationMapper::toResponse)
                .collect(Collectors.toList());
    }

    // ─── SEND EMAIL ALERT ────────────────────────────────────
    // Sends a real email using JavaMailSender
    @Override
    public void sendEmailAlert(String toEmail,
                                String subject,
                                String body) {
        log.info(">>>> Attempting to send real email to: {} <<<<", toEmail);
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(toEmail);
            message.setSubject(subject);
            message.setText(body);
            
            emailSender.send(message);
            log.info("SUCCESS: Email delivered to {}", toEmail);
        } catch (Exception e) {
            log.error("CRITICAL SMTP ERROR: Failed to send email to {}. Reason: {}", toEmail, e.getMessage());
            log.debug("Stacktrace for debugging: ", e);
        }
    }

    // ─── PRIVATE HELPER ──────────────────────────────────────
    private Notification findOrThrow(Integer notificationId) {
        return notificationRepository.findById(notificationId)
                .orElseThrow(() -> new RuntimeException(
                        "Notification not found: " + notificationId));
    }
}
