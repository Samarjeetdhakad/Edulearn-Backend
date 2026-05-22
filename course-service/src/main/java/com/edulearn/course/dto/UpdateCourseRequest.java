package com.edulearn.course.dto;

import com.edulearn.course.entity.Course;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Data;

@Data
public class UpdateCourseRequest {

    private String title;
    private String description;
    private String category;
    private Course.Level level;

    @PositiveOrZero(message = "Price cannot be negative")
    private Double price;

    private String instructorName;

    private String thumbnailUrl;
    private String language;
}