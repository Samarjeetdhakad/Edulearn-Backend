package com.edulearn.lesson.mapper;

import com.edulearn.lesson.dto.AddResourceRequest;
import com.edulearn.lesson.dto.ResourceResponse;
import com.edulearn.lesson.entity.Lesson;
import com.edulearn.lesson.entity.Resource;
import org.springframework.stereotype.Component;

@Component
public class ResourceMapper {

    // ─── AddResourceRequest → Resource Entity ────────────────
    public Resource toEntity(AddResourceRequest request, Lesson lesson) {
        return Resource.builder()
                .lesson(lesson)
                .name(request.getName())
                .fileUrl(request.getFileUrl())
                .fileType(request.getFileType())
                .sizeKb(request.getSizeKb())
                .build();
    }

    // ─── Resource Entity → ResourceResponse ──────────────────
    public ResourceResponse toResponse(Resource resource) {
        return ResourceResponse.builder()
                .resourceId(resource.getResourceId())
                .lessonId(resource.getLesson().getLessonId())
                .name(resource.getName())
                .fileUrl(resource.getFileUrl())
                .fileType(resource.getFileType())
                .sizeKb(resource.getSizeKb())
                .uploadedAt(resource.getUploadedAt())
                .build();
    }
}