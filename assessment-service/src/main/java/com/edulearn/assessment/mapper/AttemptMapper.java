package com.edulearn.assessment.mapper;

import com.edulearn.assessment.dto.AttemptResponse;
import com.edulearn.assessment.entity.Attempt;
import org.springframework.stereotype.Component;

@Component
public class AttemptMapper {

    public AttemptResponse toResponse(Attempt attempt, String message) {
        return AttemptResponse.builder()
                .attemptId(attempt.getAttemptId())
                .quizId(attempt.getQuizId())
                .studentId(attempt.getStudentId())
                .score(attempt.getScore())
                .passed(attempt.getPassed())
                .startedAt(attempt.getStartedAt())
                .submittedAt(attempt.getSubmittedAt())
                .answers(attempt.getAnswers())
                .message(message)
                .build();
    }
}