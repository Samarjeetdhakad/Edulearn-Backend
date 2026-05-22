package com.edulearn.course.dto;

import com.edulearn.course.entity.Course;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Data;

@Data
public class CreateCourseRequest {

    @NotBlank(message = "Title is required")
    private String title;

    private String description;

    @NotBlank(message = "Category is required")
    private String category;

    @NotNull(message = "Level is required")
    private Course.Level level;

    @PositiveOrZero(message = "Price cannot be negative")
    private Double price = 0.0;

//    @NotNull(message = "Instructor ID is required")
//    private Integer instructorId;

    private String instructorName;

    private String thumbnailUrl;

    private String language = "English";
}