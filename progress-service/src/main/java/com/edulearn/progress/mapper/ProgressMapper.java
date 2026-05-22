package com.edulearn.progress.mapper;

import com.edulearn.progress.dto.ProgressResponse;
import com.edulearn.progress.dto.TrackProgressRequest;
import com.edulearn.progress.entity.Progress;
import org.springframework.stereotype.Component;

@Component
public class ProgressMapper {

    // ── TrackProgressRequest → Progress Entity ────────────────
    public Progress toEntity(TrackProgressRequest request) {
        return Progress.builder()
                .studentId(request.getStudentId())
                .courseId(request.getCourseId())
                .lessonId(request.getLessonId())
                .watchedSeconds(request.getWatchedSeconds() != null
                        ? request.getWatchedSeconds() : 0)
                .isCompleted(false)
                .build();
    }

    // ── Progress Entity → ProgressResponse ───────────────────
    public ProgressResponse toResponse(Progress progress) {
        return ProgressResponse.builder()
                .progressId(progress.getProgressId())
                .studentId(progress.getStudentId())
                .courseId(progress.getCourseId())
                .lessonId(progress.getLessonId())
                .watchedSeconds(progress.getWatchedSeconds())
                .isCompleted(progress.getIsCompleted())
                .lastAccessedAt(progress.getLastAccessedAt())
                .completedAt(progress.getCompletedAt())
                .build();
    }
}