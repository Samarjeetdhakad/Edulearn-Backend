package com.edulearn.notification.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SendBulkNotificationRequest implements Serializable {

    // List of userIds to notify
    @NotEmpty(message = "At least one user ID is required")
    private List<Integer> userIds;

    @NotBlank(message = "Type is required")
    private String type;

    @NotBlank(message = "Title is required")
    private String title;

    @NotBlank(message = "Message is required")
    private String message;

    // Optional
    private Integer relatedEntityId;

    private String relatedEntityType;
}