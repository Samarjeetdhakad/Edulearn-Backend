package com.edulearn.lesson.mapper;

import com.edulearn.lesson.dto.CreateLessonRequest;
import com.edulearn.lesson.dto.LessonResponse;
import com.edulearn.lesson.dto.UpdateLessonRequest;
import com.edulearn.lesson.entity.Lesson;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class LessonMapper {

    private final ResourceMapper resourceMapper;

    // ─── CreateLessonRequest → Lesson Entity ─────────────────
    public Lesson toEntity(CreateLessonRequest request) {
        return Lesson.builder()
                .courseId(request.getCourseId())
                .title(request.getTitle())
                .contentType(request.getContentType())
                .contentUrl(request.getContentUrl())
                .durationMinutes(request.getDurationMinutes() != null ? request.getDurationMinutes() : 0)
                .orderIndex(request.getOrderIndex() != null ? request.getOrderIndex() : 0)
                .description(request.getDescription())
                .isPreview(request.getIsPreview() != null ? request.getIsPreview() : false)
                .build();
    }

    // ─── Lesson Entity → LessonResponse ──────────────────────
    public LessonResponse toResponse(Lesson lesson) {
        return LessonResponse.builder()
                .lessonId(lesson.getLessonId())
                .courseId(lesson.getCourseId())
                .title(lesson.getTitle())
                .contentType(lesson.getContentType())
                .contentUrl(lesson.getContentUrl())
                .durationMinutes(lesson.getDurationMinutes())
                .orderIndex(lesson.getOrderIndex())
                .description(lesson.getDescription())
                .isPreview(lesson.getIsPreview())
                .resources(lesson.getResources()
                        .stream()
                        .map(resourceMapper::toResponse)
                        .collect(Collectors.toList()))
                .createdAt(lesson.getCreatedAt())
                .updatedAt(lesson.getUpdatedAt())
                .build();
    }

    // ─── UpdateLessonRequest → existing Lesson Entity ────────
    public void updateEntity(UpdateLessonRequest request, Lesson lesson) {
        if (request.getTitle() != null)           lesson.setTitle(request.getTitle());
        if (request.getContentType() != null)     lesson.setContentType(request.getContentType());
        if (request.getContentUrl() != null)      lesson.setContentUrl(request.getContentUrl());
        if (request.getDurationMinutes() != null) lesson.setDurationMinutes(request.getDurationMinutes());
        if (request.getOrderIndex() != null)      lesson.setOrderIndex(request.getOrderIndex());
        if (request.getDescription() != null)     lesson.setDescription(request.getDescription());
        if (request.getIsPreview() != null)       lesson.setIsPreview(request.getIsPreview());
    }
}