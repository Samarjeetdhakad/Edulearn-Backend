package com.edulearn.notification.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

import com.edulearn.notification.dto.NotificationResponse;
import com.edulearn.notification.dto.SendNotificationRequest;
import com.edulearn.notification.entity.Notification;

class NotificationMapperTest {

    private final NotificationMapper mapper = new NotificationMapper();

    @Test
    void toEntityBuildsUnreadNotificationFromRequest() {
        SendNotificationRequest request = SendNotificationRequest.builder()
            .userId(12)
            .type("PAYMENT")
            .title("Payment Successful")
            .message("Your payment went through")
            .relatedEntityId(44)
            .relatedEntityType("COURSE")
            .build();

        Notification notification = mapper.toEntity(request);

        assertThat(notification.getUserId()).isEqualTo(12);
        assertThat(notification.getType()).isEqualTo("PAYMENT");
        assertThat(notification.getIsRead()).isFalse();
        assertThat(notification.getRelatedEntityId()).isEqualTo(44);
    }

    @Test
    void toResponseMapsPersistedFields() {
        Notification notification = Notification.builder()
            .notificationId(7)
            .userId(12)
            .type("ENROLLMENT")
            .title("Welcome")
            .message("You are enrolled")
            .isRead(true)
            .createdAt(LocalDateTime.now())
            .relatedEntityId(19)
            .relatedEntityType("COURSE")
            .build();

        NotificationResponse response = mapper.toResponse(notification);

        assertThat(response.getNotificationId()).isEqualTo(7);
        assertThat(response.getUserId()).isEqualTo(12);
        assertThat(response.getIsRead()).isTrue();
        assertThat(response.getRelatedEntityType()).isEqualTo("COURSE");
    }
}
