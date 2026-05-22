package com.edulearn.lesson.dto;

import com.edulearn.lesson.entity.Lesson;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateLessonRequest {

    @NotNull(message = "Course ID is required")
    private Integer courseId;

    @NotBlank(message = "Title is required")
    private String title;

    @NotNull(message = "Content type is required")
    private Lesson.ContentType contentType;

    private String contentUrl;

    private Integer durationMinutes = 0;

    private Integer orderIndex = 0;

    private String description;

    private Boolean isPreview = false;
}