package com.edulearn.lesson.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class ResourceResponse {

    private Integer resourceId;
    private Integer lessonId;
    private String name;
    private String fileUrl;
    private String fileType;
    private Long sizeKb;
    private LocalDateTime uploadedAt;
}