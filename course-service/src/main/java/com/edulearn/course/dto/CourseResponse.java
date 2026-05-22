package com.edulearn.course.dto;

import com.edulearn.course.entity.Course;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class CourseResponse {

    private Integer courseId;
    private String title;
    private String description;
    private String category;
    private Course.Level level;
    private Double price;
    private Integer instructorId;
    private String instructorName;
    private String thumbnailUrl;
    private Integer totalDuration;
    private Boolean isPublished;
    private String language;
    private Course.ApprovalStatus approvalStatus;
    private Double rating;
    private Integer totalEnrollments;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}