package com.edulearn.assessment.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Map;

@Data
@Builder
public class AttemptResponse {

    private Integer attemptId;
    private Integer quizId;
    private Integer studentId;
    private Integer score;
    private Boolean passed;
    private LocalDateTime startedAt;
    private LocalDateTime submittedAt;
    private Map<Integer, String> answers;
    private String message;
}