package com.edulearn.notification.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SendNotificationRequest implements Serializable {

    @NotNull(message = "User ID is required")
    private Integer userId;

    @NotBlank(message = "Type is required")
    private String type;  // ENROLLMENT, PAYMENT, QUIZ, CERTIFICATE, COURSE

    @NotBlank(message = "Title is required")
    private String title;

    @NotBlank(message = "Message is required")
    private String message;

    // Optional - for deep linking
    private Integer relatedEntityId;

    private String relatedEntityType;
}