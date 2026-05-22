package com.edulearn.notification.serviceimpl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.util.ReflectionTestUtils;

import com.edulearn.notification.client.AuthClient;
import com.edulearn.notification.client.CourseClient;
import com.edulearn.notification.dto.CourseResponse;
import com.edulearn.notification.dto.NotificationResponse;
import com.edulearn.notification.dto.SendBulkNotificationRequest;
import com.edulearn.notification.dto.SendNotificationRequest;
import com.edulearn.notification.dto.UserProfileResponse;
import com.edulearn.notification.entity.Notification;
import com.edulearn.notification.mapper.NotificationMapper;
import com.edulearn.notification.repository.NotificationRepository;

@ExtendWith(MockitoExtension.class)
class NotificationServiceImplTest {

    @Mock
    private NotificationRepository notificationRepository;

    @Mock
    private NotificationMapper notificationMapper;

    @Mock
    private JavaMailSender emailSender;

    @Mock
    private AuthClient authClient;

    @Mock
    private CourseClient courseClient;

    @InjectMocks
    private NotificationServiceImpl notificationService;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(notificationService, "fromEmail", "noreply@edulearn.com");
    }

    @Test
    void sendNotificationSavesAndEmailsForEnrollment() {
        SendNotificationRequest request = SendNotificationRequest.builder()
            .userId(3)
            .type("ENROLLMENT")
            .title("Enrollment Confirmed")
            .message("You are enrolled!")
            .relatedEntityId(10)
            .relatedEntityType("COURSE")
            .build();
        Notification notification = baseNotification();
        UserProfileResponse user = UserProfileResponse.builder()
            .userId(3)
            .fullName("Sam Learner")
            .email("sam@example.com")
            .build();

        when(notificationMapper.toEntity(request)).thenReturn(notification);
        when(authClient.getProfile(3)).thenReturn(user);
        when(courseClient.getCourseById(10)).thenReturn(new CourseResponse(10, "Spring Boot Mastery"));

        notificationService.sendNotification(request);

        verify(notificationRepository).save(notification);
        ArgumentCaptor<SimpleMailMessage> messageCaptor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(emailSender).send(messageCaptor.capture());
        assertThat(messageCaptor.getValue().getFrom()).isEqualTo("noreply@edulearn.com");
        assertThat(messageCaptor.getValue().getTo()).containsExactly("sam@example.com");
        assertThat(messageCaptor.getValue().getSubject()).isEqualTo("Enrollment Confirmed");
        assertThat(messageCaptor.getValue().getText()).contains("Sam Learner", "Spring Boot Mastery");
    }

    @Test
    void sendNotificationSavesButSkipsEmailWhenProfileLookupFails() {
        SendNotificationRequest request = SendNotificationRequest.builder()
            .userId(9)
            .type("PAYMENT")
            .title("Payment Successful")
            .message("Paid")
            .relatedEntityId(11)
            .build();
        Notification notification = baseNotification();

        when(notificationMapper.toEntity(request)).thenReturn(notification);
        doThrow(new RuntimeException("auth down")).when(authClient).getProfile(9);

        notificationService.sendNotification(request);

        verify(notificationRepository).save(notification);
        verify(emailSender, never()).send(any(SimpleMailMessage.class));
    }

    @Test
    void sendNotificationForNonCriticalTypeOnlyPersists() {
        SendNotificationRequest request = SendNotificationRequest.builder()
            .userId(8)
            .type("QUIZ")
            .title("Quiz Reminder")
            .message("Attempt your quiz")
            .build();
        Notification notification = baseNotification();

        when(notificationMapper.toEntity(request)).thenReturn(notification);

        notificationService.sendNotification(request);

        verify(notificationRepository).save(notification);
        verify(authClient, never()).getProfile(any());
        verify(emailSender, never()).send(any(SimpleMailMessage.class));
    }

    @Test
    void sendBulkNotificationSavesAndEmailsApprovalRecipients() {
        SendBulkNotificationRequest request = SendBulkNotificationRequest.builder()
            .userIds(List.of(1, 2))
            .type("APPROVAL")
            .title("Course Approval Needed")
            .message("Please review this course")
            .build();
        when(authClient.getProfile(1)).thenReturn(UserProfileResponse.builder().userId(1).fullName("Admin One").email("one@example.com").build());
        when(authClient.getProfile(2)).thenReturn(UserProfileResponse.builder().userId(2).fullName("Admin Two").email("two@example.com").build());

        notificationService.sendBulkNotification(request);

        ArgumentCaptor<List<Notification>> notificationsCaptor = ArgumentCaptor.forClass(List.class);
        verify(notificationRepository).saveAll(notificationsCaptor.capture());
        assertThat(notificationsCaptor.getValue()).hasSize(2);
        verify(emailSender, times(2)).send(any(SimpleMailMessage.class));
    }

    @Test
    void sendBulkNotificationForNonApprovalDoesNotEmail() {
        SendBulkNotificationRequest request = SendBulkNotificationRequest.builder()
            .userIds(List.of(1, 2))
            .type("COURSE")
            .title("Course Updated")
            .message("Course details changed")
            .build();

        notificationService.sendBulkNotification(request);

        verify(notificationRepository).saveAll(any(List.class));
        verify(emailSender, never()).send(any(SimpleMailMessage.class));
    }

    @Test
    void sendBulkNotification_shouldHandleEmptyUserList() {
        SendBulkNotificationRequest request = SendBulkNotificationRequest.builder()
            .userIds(List.of())
            .type("INFO")
            .title("Update")
            .message("Maintenance scheduled")
            .build();
        notificationService.sendBulkNotification(request);
        verify(notificationRepository, never()).saveAll(any(List.class));
    }

    @Test
    void markAsReadUpdatesNotification() {
        Notification notification = baseNotification();
        notification.setIsRead(false);
        when(notificationRepository.findById(5)).thenReturn(Optional.of(notification));

        notificationService.markAsRead(5);

        assertThat(notification.getIsRead()).isTrue();
        verify(notificationRepository).save(notification);
    }

    @Test
    void markAsReadThrowsWhenNotificationIsMissing() {
        when(notificationRepository.findById(99)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class, () -> notificationService.markAsRead(99));

        assertThat(exception.getMessage()).isEqualTo("Notification not found: 99");
    }

    @Test
    void markAllReadUpdatesAllUnreadNotifications() {
        Notification first = baseNotification();
        first.setIsRead(false);
        Notification second = baseNotification();
        second.setNotificationId(2);
        second.setIsRead(false);
        when(notificationRepository.findByUserIdAndIsRead(4, false)).thenReturn(List.of(first, second));

        notificationService.markAllRead(4);

        assertThat(first.getIsRead()).isTrue();
        assertThat(second.getIsRead()).isTrue();
        verify(notificationRepository).saveAll(List.of(first, second));
    }

    @Test
    void getByUserMapsRepositoryResults() {
        Notification notification = baseNotification();
        NotificationResponse response = NotificationResponse.builder().notificationId(1).userId(3).title("Saved").build();
        when(notificationRepository.findByUserId(3)).thenReturn(List.of(notification));
        when(notificationMapper.toResponse(notification)).thenReturn(response);

        List<NotificationResponse> result = notificationService.getByUser(3);

        assertThat(result).containsExactly(response);
    }

    @Test
    void getUnreadCountDelegatesToRepository() {
        when(notificationRepository.countByUserIdAndIsRead(3, false)).thenReturn(6);

        assertThat(notificationService.getUnreadCount(3)).isEqualTo(6);
    }

    @Test
    void deleteNotificationDeletesWhenPresent() {
        when(notificationRepository.findById(7)).thenReturn(Optional.of(baseNotification()));
        notificationService.deleteNotification(7);
        verify(notificationRepository).deleteByNotificationId(7);
    }

    @Test
    void deleteNotification_shouldThrowWhenMissing() {
        when(notificationRepository.findById(99)).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> notificationService.deleteNotification(99));
        verify(notificationRepository, never()).deleteByNotificationId(99);
    }

    @Test
    void getAllMapsEveryNotification() {
        Notification notification = baseNotification();
        NotificationResponse response = NotificationResponse.builder().notificationId(1).title("Saved").build();
        when(notificationRepository.findAll()).thenReturn(List.of(notification));
        when(notificationMapper.toResponse(notification)).thenReturn(response);

        assertThat(notificationService.getAll()).containsExactly(response);
    }

    @Test
    void sendEmailAlertBuildsAndSendsEmail() {
        notificationService.sendEmailAlert("target@example.com", "Subject", "Body");

        ArgumentCaptor<SimpleMailMessage> messageCaptor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(emailSender).send(messageCaptor.capture());
        assertThat(messageCaptor.getValue().getFrom()).isEqualTo("noreply@edulearn.com");
        assertThat(messageCaptor.getValue().getTo()).containsExactly("target@example.com");
        assertThat(messageCaptor.getValue().getText()).isEqualTo("Body");
    }

    @Test
    void sendEmailAlertSwallowsMailErrors() {
        doThrow(new RuntimeException("smtp down")).when(emailSender).send(any(SimpleMailMessage.class));

        assertDoesNotThrow(() -> notificationService.sendEmailAlert("target@example.com", "Subject", "Body"));
    }

    @Test
    void sendNotification_shouldHandleNullType() {
        SendNotificationRequest request = SendNotificationRequest.builder()
            .userId(1)
            .type(null)
            .title("Update")
            .build();
        when(notificationMapper.toEntity(request)).thenReturn(new Notification());
        notificationService.sendNotification(request);
        verify(notificationRepository).save(any());
    }

    @Test
    void sendNotification_shouldHandlePaymentType() {
        SendNotificationRequest request = SendNotificationRequest.builder()
            .userId(5)
            .type("PAYMENT")
            .title("Payment Success")
            .message("Amount: $50")
            .relatedEntityId(101)
            .build();
        when(notificationMapper.toEntity(request)).thenReturn(new Notification());
        when(authClient.getProfile(5)).thenReturn(UserProfileResponse.builder().email("user@test.com").build());
        when(courseClient.getCourseById(101)).thenReturn(new CourseResponse(101, "Java"));

        notificationService.sendNotification(request);

        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(emailSender).send(captor.capture());
        assertThat(captor.getValue().getText()).contains("PAYMENT RECEIPT", "Java", "$50");
    }

    @Test
    void sendNotification_shouldHandleEmptyEmail() {
        SendNotificationRequest request = SendNotificationRequest.builder()
            .userId(5)
            .type("ENROLLMENT")
            .build();
        when(notificationMapper.toEntity(request)).thenReturn(new Notification());
        when(authClient.getProfile(5)).thenReturn(UserProfileResponse.builder().email(" ").build());

        notificationService.sendNotification(request);

        verify(emailSender, never()).send(any(SimpleMailMessage.class));
    }

    @Test
    void sendNotification_shouldHandleCourseClientError() {
        SendNotificationRequest request = SendNotificationRequest.builder()
            .userId(5)
            .type("ENROLLMENT")
            .relatedEntityId(99)
            .build();
        when(notificationMapper.toEntity(request)).thenReturn(new Notification());
        when(authClient.getProfile(5)).thenReturn(UserProfileResponse.builder().email("user@test.com").build());
        when(courseClient.getCourseById(99)).thenThrow(new RuntimeException("client error"));

        notificationService.sendNotification(request);

        verify(emailSender).send(any(SimpleMailMessage.class)); // Still sends even if course name is "Course"
    }

    @Test
    void sendNotification_shouldHandleNullRelatedEntityId() {
        SendNotificationRequest request = SendNotificationRequest.builder()
            .userId(5)
            .type("ENROLLMENT")
            .relatedEntityId(null)
            .build();
        when(notificationMapper.toEntity(request)).thenReturn(new Notification());
        when(authClient.getProfile(5)).thenReturn(UserProfileResponse.builder().email("user@test.com").build());

        notificationService.sendNotification(request);

        verify(courseClient, never()).getCourseById(any());
        verify(emailSender).send(any(SimpleMailMessage.class));
    }

    @Test
    void sendNotification_shouldHandleNullUserName() {
        SendNotificationRequest request = SendNotificationRequest.builder()
            .userId(5)
            .type("ENROLLMENT")
            .build();
        when(notificationMapper.toEntity(request)).thenReturn(new Notification());
        when(authClient.getProfile(5)).thenReturn(UserProfileResponse.builder().email("user@test.com").fullName(null).build());

        notificationService.sendNotification(request);

        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(emailSender).send(captor.capture());
        assertThat(captor.getValue().getText()).contains("Dear Learner");
    }

    @Test
    void sendBulkNotification_shouldHandleNullUserList() {
        SendBulkNotificationRequest request = SendBulkNotificationRequest.builder()
            .userIds(null)
            .build();
        notificationService.sendBulkNotification(request);
        verify(notificationRepository, never()).saveAll(any());
    }

    @Test
    void sendBulkNotification_shouldHandleAuthClientErrorInLoop() {
        SendBulkNotificationRequest request = SendBulkNotificationRequest.builder()
            .userIds(List.of(1, 2))
            .type("APPROVAL")
            .build();
        when(authClient.getProfile(1)).thenThrow(new RuntimeException("loop error"));
        when(authClient.getProfile(2)).thenReturn(UserProfileResponse.builder().email("two@test.com").build());

        notificationService.sendBulkNotification(request);

        verify(emailSender, times(1)).send(any(SimpleMailMessage.class)); // Only user 2 gets email
    }

    @Test
    void sendNotification_shouldHandleNullEmail() {
        SendNotificationRequest request = SendNotificationRequest.builder()
            .userId(5)
            .type("ENROLLMENT")
            .build();
        when(notificationMapper.toEntity(request)).thenReturn(new Notification());
        when(authClient.getProfile(5)).thenReturn(UserProfileResponse.builder().email(null).build());

        notificationService.sendNotification(request);

        verify(emailSender, never()).send(any(SimpleMailMessage.class));
    }

    @Test
    void sendNotification_shouldHandleNullCourseResponse() {
        SendNotificationRequest request = SendNotificationRequest.builder()
            .userId(5)
            .type("ENROLLMENT")
            .relatedEntityId(10)
            .build();
        when(notificationMapper.toEntity(request)).thenReturn(new Notification());
        when(authClient.getProfile(5)).thenReturn(UserProfileResponse.builder().email("user@test.com").build());
        when(courseClient.getCourseById(10)).thenReturn(null);

        notificationService.sendNotification(request);

        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(emailSender).send(captor.capture());
        assertThat(captor.getValue().getText()).contains("enrolled in: Course");
    }

    @Test
    void sendBulkNotification_shouldHandleNullUserNameInLoop() {
        SendBulkNotificationRequest request = SendBulkNotificationRequest.builder()
            .userIds(List.of(1))
            .type("APPROVAL")
            .build();
        when(authClient.getProfile(1)).thenReturn(UserProfileResponse.builder().email("admin@test.com").fullName(null).build());

        notificationService.sendBulkNotification(request);

        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(emailSender).send(captor.capture());
        assertThat(captor.getValue().getText()).contains("Dear Admin");
    }

    @Test
    void markAllRead_shouldHandleEmptyUnreadList() {
        when(notificationRepository.findByUserIdAndIsRead(5, false)).thenReturn(List.of());
        notificationService.markAllRead(5);
        verify(notificationRepository, times(1)).saveAll(any());
    }

    @Test
    void sendBulkNotification_shouldHandleNullType() {
        SendBulkNotificationRequest request = SendBulkNotificationRequest.builder()
            .userIds(List.of(1))
            .type(null)
            .build();
        notificationService.sendBulkNotification(request);
        verify(notificationRepository).saveAll(any());
    }

    @Test
    void sendBulkNotification_shouldHandleNullUserInLoop() {
        SendBulkNotificationRequest request = SendBulkNotificationRequest.builder()
            .userIds(List.of(1))
            .type("APPROVAL")
            .build();
        when(authClient.getProfile(1)).thenReturn(null);
        notificationService.sendBulkNotification(request);
        verify(emailSender, never()).send(any(SimpleMailMessage.class));
    }

    @Test
    void sendBulkNotification_shouldHandleNullEmailInLoop() {
        SendBulkNotificationRequest request = SendBulkNotificationRequest.builder()
            .userIds(List.of(1))
            .type("APPROVAL")
            .build();
        when(authClient.getProfile(1)).thenReturn(UserProfileResponse.builder().email(null).build());
        notificationService.sendBulkNotification(request);
        verify(emailSender, never()).send(any(SimpleMailMessage.class));
    }

    @Test
    void sendNotification_shouldHandleGeneralFailure() {
        SendNotificationRequest request = SendNotificationRequest.builder()
            .userId(5)
            .type("PAYMENT")
            .build();
        when(notificationMapper.toEntity(any(SendNotificationRequest.class))).thenReturn(new Notification());
        when(authClient.getProfile(5)).thenReturn(UserProfileResponse.builder().email("user@test.com").build());

        // Use reflection to mock or just force a failure by passing invalid data if possible
        // Actually, let's just use a more direct way: mock the mapper to throw on a specific call
        // but the try block starts AFTER toEntity.
        
        // Wait, if request.getMessage() throws? 
        SendNotificationRequest mockRequest = org.mockito.Mockito.mock(SendNotificationRequest.class);
        when(mockRequest.getUserId()).thenReturn(5);
        when(mockRequest.getType()).thenReturn("PAYMENT");
        when(mockRequest.getMessage()).thenThrow(new RuntimeException("forced error"));

        notificationService.sendNotification(mockRequest);

        // verify that it doesn't crash
        verify(notificationRepository).save(any());
    }

    private Notification baseNotification() {
        return Notification.builder()
            .notificationId(1)
            .userId(3)
            .type("ENROLLMENT")
            .title("Saved")
            .message("Saved message")
            .isRead(false)
            .createdAt(LocalDateTime.now())
            .relatedEntityId(10)
            .relatedEntityType("COURSE")
            .build();
    }
}
