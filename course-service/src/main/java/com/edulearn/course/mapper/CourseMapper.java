package com.edulearn.course.mapper;

import com.edulearn.course.dto.CourseResponse;
import com.edulearn.course.dto.CreateCourseRequest;
import com.edulearn.course.dto.UpdateCourseRequest;
import com.edulearn.course.entity.Course;
import org.springframework.stereotype.Component;

@Component
public class CourseMapper {

    // ─── CreateCourseRequest → Course Entity ─────────────────
    public Course toEntity(CreateCourseRequest request) {
        return Course.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .category(request.getCategory())
                .level(request.getLevel())
                .price(request.getPrice() != null ? request.getPrice() : 0.0)
//                .instructorId(request.getInstructorId())
                .instructorName(request.getInstructorName())
                .thumbnailUrl(request.getThumbnailUrl())
                .language(request.getLanguage() != null ? request.getLanguage() : "English")
                .isPublished(false)
                .approvalStatus(Course.ApprovalStatus.DRAFT)
                .totalDuration(0)
                .rating(0.0)
                .totalEnrollments(0)
                .build();
    }

    // ─── Course Entity → CourseResponse ──────────────────────
    public CourseResponse toResponse(Course course) {
        if (course == null) return null;
        return CourseResponse.builder()
                .courseId(course.getCourseId())
                .title(course.getTitle())
                .description(course.getDescription())
                .category(course.getCategory())
                .level(course.getLevel())
                .price(course.getPrice())
                .instructorId(course.getInstructorId())
                .instructorName(course.getInstructorName())
                .thumbnailUrl(course.getThumbnailUrl())
                .totalDuration(course.getTotalDuration())
                .isPublished(course.getIsPublished() != null ? course.getIsPublished() : false)
                .language(course.getLanguage())
                .approvalStatus(course.getApprovalStatus())
                .rating(course.getRating())
                .totalEnrollments(course.getTotalEnrollments())
                .createdAt(course.getCreatedAt())
                .updatedAt(course.getUpdatedAt())
                .build();
    }

    // ─── UpdateCourseRequest → existing Course Entity ────────
    public void updateEntity(UpdateCourseRequest request, Course course) {
        if (request.getTitle() != null)        course.setTitle(request.getTitle());
        if (request.getDescription() != null)  course.setDescription(request.getDescription());
        if (request.getCategory() != null)     course.setCategory(request.getCategory());
        if (request.getLevel() != null)        course.setLevel(request.getLevel());
        if (request.getPrice() != null)        course.setPrice(request.getPrice());
        if (request.getInstructorName() != null) course.setInstructorName(request.getInstructorName());
        if (request.getThumbnailUrl() != null) course.setThumbnailUrl(request.getThumbnailUrl());
        if (request.getLanguage() != null)     course.setLanguage(request.getLanguage());
    }
}