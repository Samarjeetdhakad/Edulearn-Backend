package com.edulearn.discussion.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class ReplyResponse {

    private Integer replyId;
    private Integer threadId;
    private Integer authorId;
    private String authorRole;
    private String body;
    private Boolean isAccepted;
    private Integer upvotes;
    private LocalDateTime createdAt;
}