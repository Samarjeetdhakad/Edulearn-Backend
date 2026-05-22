package com.edulearn.discussion.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SendNotificationRequest {
    private Integer userId;
    private String type;
    private String title;
    private String message;
    private Integer relatedEntityId;
    private String relatedEntityType;
}
