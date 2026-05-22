package com.edulearn.assessment.mapper;

import com.edulearn.assessment.dto.AttemptResponse;
import com.edulearn.assessment.entity.Attempt;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AttemptMapperTest {

    private final AttemptMapper attemptMapper = new AttemptMapper();

    @Test
    void toResponse_shouldMapAttemptFieldsAndMessage() {
        Attempt attempt = Attempt.builder()
                .attemptId(10)
                .quizId(1)
                .studentId(2001)
                .score(85)
                .passed(true)
                .startedAt(LocalDateTime.of(2026, 5, 11, 15, 10))
                .submittedAt(LocalDateTime.of(2026, 5, 11, 15, 20))
                .answers(Map.of(11, "A"))
                .build();

        AttemptResponse response = attemptMapper.toResponse(attempt, "Well done");

        assertEquals(10, response.getAttemptId());
        assertEquals(1, response.getQuizId());
        assertEquals(2001, response.getStudentId());
        assertEquals(85, response.getScore());
        assertEquals(true, response.getPassed());
        assertEquals("Well done", response.getMessage());
        assertEquals(Map.of(11, "A"), response.getAnswers());
    }
}
