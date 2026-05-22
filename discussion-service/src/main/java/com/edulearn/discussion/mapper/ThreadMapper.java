package com.edulearn.discussion.mapper;

import com.edulearn.discussion.dto.CreateThreadRequest;
import com.edulearn.discussion.dto.ThreadResponse;
import com.edulearn.discussion.entity.DiscussionThread;
import org.springframework.stereotype.Component;

@Component
public class ThreadMapper {

    // ── CreateThreadRequest → DiscussionThread Entity ─────────
    public DiscussionThread toEntity(CreateThreadRequest request) {
        return DiscussionThread.builder()
                .courseId(request.getCourseId())
                .lessonId(request.getLessonId())
                .authorId(request.getAuthorId())
                .authorRole(request.getAuthorRole() != null ? request.getAuthorRole() : "STUDENT")
                .title(request.getTitle())
                .body(request.getBody())
                .isPinned(false)
                .isClosed(false)
                .build();
    }

    // ── DiscussionThread Entity → ThreadResponse ──────────────
    public ThreadResponse toResponse(DiscussionThread thread) {
        return ThreadResponse.builder()
                .threadId(thread.getThreadId())
                .courseId(thread.getCourseId())
                .lessonId(thread.getLessonId())
                .authorId(thread.getAuthorId())
                .authorRole(thread.getAuthorRole())
                .title(thread.getTitle())
                .body(thread.getBody())
                .isPinned(thread.getIsPinned())
                .isClosed(thread.getIsClosed())
                .repliesCount(thread.getReplies().size())
                .createdAt(thread.getCreatedAt())
                .updatedAt(thread.getUpdatedAt())
                .build();
    }
}