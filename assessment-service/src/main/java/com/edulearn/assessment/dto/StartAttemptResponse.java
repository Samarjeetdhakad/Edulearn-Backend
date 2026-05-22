package com.edulearn.assessment.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class StartAttemptResponse {

    private Integer attemptId;
    private Integer quizId;
    private Integer studentId;
    private String quizTitle;
    private Integer timeLimitMinutes;
    private LocalDateTime startedAt;
    // Questions shown WITHOUT correctAnswer
    private List<QuestionResponse> questions;
}