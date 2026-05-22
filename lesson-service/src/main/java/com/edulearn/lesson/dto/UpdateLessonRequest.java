package com.edulearn.lesson.dto;

import com.edulearn.lesson.entity.Lesson;
import lombok.Data;

@Data
public class UpdateLessonRequest {

    private String title;

    private Lesson.ContentType contentType;

    private String contentUrl;

    private Integer durationMinutes;

    private Integer orderIndex;

    private String description;

    private Boolean isPreview;
}