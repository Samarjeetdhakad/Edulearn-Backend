package com.edulearn.assessment.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.Map;

@Data
public class SubmitAttemptRequest {

    @NotNull(message = "Attempt ID is required")
    private Integer attemptId;

    // questionId → studentAnswer
    @NotNull(message = "Answers are required")
    private Map<Integer, String> answers;
}