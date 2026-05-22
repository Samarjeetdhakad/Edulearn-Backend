package com.edulearn.progress.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class ProgressResponse {

    private Integer progressId;
    private Integer studentId;
    private Integer courseId;
    private Integer lessonId;
    private Integer watchedSeconds;
    private Boolean isCompleted;
    private LocalDateTime lastAccessedAt;
    private LocalDateTime completedAt;
}