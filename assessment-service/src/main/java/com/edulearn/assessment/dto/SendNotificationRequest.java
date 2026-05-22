package com.edulearn.assessment.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SendNotificationRequest implements Serializable {
    private Integer userId;
    private String type;
    private String title;
    private String message;
    private Integer relatedEntityId;
    private String relatedEntityType;
}
