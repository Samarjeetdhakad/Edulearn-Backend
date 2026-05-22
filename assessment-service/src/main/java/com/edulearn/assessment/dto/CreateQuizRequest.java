package com.edulearn.assessment.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateQuizRequest {

    @NotNull(message = "Course ID is required")
    private Integer courseId;

    @NotBlank(message = "Title is required")
    private String title;

    private String description;

    private Integer timeLimitMinutes = 0;

    private Integer passingScore = 60;

    private Integer maxAttempts = 3;
}