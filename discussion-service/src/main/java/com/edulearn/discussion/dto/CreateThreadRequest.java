package com.edulearn.discussion.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateThreadRequest {

    @NotNull(message = "Course ID is required")
    private Integer courseId;

    // Optional - thread can be linked to a specific lesson
    private Integer lessonId;

    @NotNull(message = "Author ID is required")
    private Integer authorId;

    private String authorRole;

    @NotBlank(message = "Title is required")
    private String title;

    @NotBlank(message = "Body is required")
    private String body;
}