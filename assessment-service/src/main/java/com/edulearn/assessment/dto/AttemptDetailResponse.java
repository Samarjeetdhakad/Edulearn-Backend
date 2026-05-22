package com.edulearn.assessment.dto;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Data
@Builder
public class AttemptDetailResponse {
    private Integer attemptId;
    private Integer quizId;
    private String quizTitle;
    private Integer score;
    private Boolean passed;
    private LocalDateTime submittedAt;
    private Map<Integer, String> studentAnswers;
    private List<QuestionDetail> questions;

    @Data
    @Builder
    public static class QuestionDetail {
        private Integer questionId;
        private String text;
        private String type;
        private List<String> options;
        private String correctAnswer;
        private String studentAnswer;
        private boolean isCorrect;
        private Integer marks;
    }
}
