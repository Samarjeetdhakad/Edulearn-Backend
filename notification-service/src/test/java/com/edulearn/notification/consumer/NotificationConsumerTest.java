package com.edulearn.notification.consumer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.edulearn.notification.client.AuthClient;
import com.edulearn.notification.dto.SendBulkNotificationRequest;
import com.edulearn.notification.dto.SendNotificationRequest;
import com.edulearn.notification.dto.UserProfileResponse;
import com.edulearn.notification.service.NotificationService;

@ExtendWith(MockitoExtension.class)
class NotificationConsumerTest {

    @Mock
    private NotificationService notificationService;

    @Mock
    private AuthClient authClient;

    @InjectMocks
    private NotificationConsumer consumer;

    @Test
    void consumeNotificationDelegatesSingleUserRequests() {
        SendNotificationRequest request = requestWithUserId(5);

        consumer.consumeNotification(request);

        verify(notificationService).sendNotification(request);
    }

    @Test
    void consumeNotificationBroadcastsToAllUsersWhenUserIdIsMinusOne() {
        SendNotificationRequest request = requestWithUserId(-1);
        when(authClient.getAllUsers()).thenReturn(List.of(
            UserProfileResponse.builder().userId(1).build(),
            UserProfileResponse.builder().userId(2).build()
        ));

        consumer.consumeNotification(request);

        ArgumentCaptor<SendBulkNotificationRequest> captor = ArgumentCaptor.forClass(SendBulkNotificationRequest.class);
        verify(notificationService).sendBulkNotification(captor.capture());
        assertThat(captor.getValue().getUserIds()).containsExactly(1, 2);
        assertThat(captor.getValue().getTitle()).isEqualTo(request.getTitle());
    }

    @Test
    void consumeNotificationBroadcastsToAdminsWhenUserIdIsMinusTwo() {
        SendNotificationRequest request = requestWithUserId(-2);
        when(authClient.getUsersByRole("ADMIN")).thenReturn(List.of(
            UserProfileResponse.builder().userId(10).build()
        ));

        consumer.consumeNotification(request);

        ArgumentCaptor<SendBulkNotificationRequest> captor = ArgumentCaptor.forClass(SendBulkNotificationRequest.class);
        verify(notificationService).sendBulkNotification(captor.capture());
        assertThat(captor.getValue().getUserIds()).containsExactly(10);
    }

    @Test
    void consumeNotificationSkipsAdminBroadcastWhenNoAdminsAreFound() {
        SendNotificationRequest request = requestWithUserId(-2);
        when(authClient.getUsersByRole("ADMIN")).thenReturn(List.of());

        consumer.consumeNotification(request);

        verify(notificationService, never()).sendBulkNotification(any(SendBulkNotificationRequest.class));
    }

    @Test
    void consumeNotificationSwallowsUnexpectedErrors() {
        SendNotificationRequest request = requestWithUserId(-1);
        when(authClient.getAllUsers()).thenThrow(new RuntimeException("auth unavailable"));

        assertDoesNotThrow(() -> consumer.consumeNotification(request));
    }

    @Test
    void consumeNotification_shouldHandleNullUserId() {
        SendNotificationRequest request = SendNotificationRequest.builder()
            .userId(null)
            .build();
        consumer.consumeNotification(request);
        verify(notificationService).sendNotification(request);
    }

    @Test
    void consumeNotification_shouldHandleNullAdminList() {
        SendNotificationRequest request = requestWithUserId(-2);
        when(authClient.getUsersByRole("ADMIN")).thenReturn(null);

        consumer.consumeNotification(request);

        verify(notificationService, never()).sendBulkNotification(any());
    }

    private SendNotificationRequest requestWithUserId(int userId) {
        return SendNotificationRequest.builder()
            .userId(userId)
            .type("COURSE")
            .title("Title")
            .message("Message")
            .relatedEntityId(8)
            .relatedEntityType("COURSE")
            .build();
    }
}
