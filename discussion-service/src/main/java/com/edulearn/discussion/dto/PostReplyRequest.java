package com.edulearn.discussion.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class PostReplyRequest {

    @NotNull(message = "Thread ID is required")
    private Integer threadId;

    @NotNull(message = "Author ID is required")
    private Integer authorId;

    private String authorRole;

    @NotBlank(message = "Body is required")
    private String body;
}