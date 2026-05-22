package com.edulearn.progress.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class TrackProgressRequest {

    @NotNull(message = "Student ID is required")
    private Integer studentId;

    @NotNull(message = "Course ID is required")
    private Integer courseId;

    @NotNull(message = "Lesson ID is required")
    private Integer lessonId;

    // Watched seconds to update
    private Integer watchedSeconds = 0;
}