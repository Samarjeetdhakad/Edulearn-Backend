package com.edulearn.discussion.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class ThreadResponse {

    private Integer threadId;
    private Integer courseId;
    private Integer lessonId;
    private Integer authorId;
    private String authorRole;
    private String title;
    private String body;
    private Boolean isPinned;
    private Boolean isClosed;
    private Integer repliesCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}