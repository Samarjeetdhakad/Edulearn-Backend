package com.edulearn.lesson.dto;

import com.edulearn.lesson.entity.Lesson;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class LessonResponse {

    private Integer lessonId;
    private Integer courseId;
    private String title;
    private Lesson.ContentType contentType;
    private String contentUrl;
    private Integer durationMinutes;
    private Integer orderIndex;
    private String description;
    private Boolean isPreview;
    private List<ResourceResponse> resources;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}