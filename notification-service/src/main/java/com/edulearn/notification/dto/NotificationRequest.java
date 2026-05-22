package com.edulearn.notification.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class NotificationRequest implements Serializable {
    private Long userId;
    private String title;
    private String message;
    private String type; // e.g., PAYMENT, ENROLLMENT, COURSE, ASSESSMENT
}
