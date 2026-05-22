package com.edulearn.assessment.mapper;

import com.edulearn.assessment.dto.CreateQuizRequest;
import com.edulearn.assessment.dto.QuizResponse;
import com.edulearn.assessment.dto.UpdateQuizRequest;
import com.edulearn.assessment.entity.Question;
import com.edulearn.assessment.entity.Quiz;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class QuizMapperTest {

    private QuizMapper quizMapper;

    @BeforeEach
    void setUp() {
        quizMapper = new QuizMapper(new QuestionMapper());
    }

    @Test
    void toEntity_shouldMapRequestAndApplyDefaults() {
        CreateQuizRequest request = new CreateQuizRequest();
        request.setCourseId(101);
        request.setTitle("Java Basics");
        request.setDescription("Introduction quiz");
        request.setTimeLimitMinutes(null);
        request.setPassingScore(null);
        request.setMaxAttempts(null);

        Quiz quiz = quizMapper.toEntity(request);

        assertEquals(101, quiz.getCourseId());
        assertEquals("Java Basics", quiz.getTitle());
        assertEquals("Introduction quiz", quiz.getDescription());
        assertEquals(0, quiz.getTimeLimitMinutes());
        assertEquals(60, quiz.getPassingScore());
        assertEquals(3, quiz.getMaxAttempts());
        assertFalse(quiz.getIsPublished());
    }

    @Test
    void toResponse_shouldMapQuizAndNestedQuestions() {
        Quiz quiz = Quiz.builder()
                .quizId(1)
                .courseId(101)
                .title("Backend Quiz")
                .description("Module 1")
                .timeLimitMinutes(20)
                .passingScore(70)
                .maxAttempts(2)
                .isPublished(true)
                .createdAt(LocalDateTime.of(2026, 5, 11, 15, 0))
                .updatedAt(LocalDateTime.of(2026, 5, 11, 15, 5))
                .build();

        Question question = Question.builder()
                .questionId(11)
                .quiz(quiz)
                .text("What is Spring?")
                .type(Question.QuestionType.MCQ)
                .options(List.of("Framework", "Database"))
                .correctAnswer("Framework")
                .marks(2)
                .orderIndex(1)
                .build();
        quiz.setQuestions(List.of(question));

        QuizResponse response = quizMapper.toResponse(quiz);

        assertEquals(1, response.getQuizId());
        assertEquals(101, response.getCourseId());
        assertEquals(1, response.getTotalQuestions());
        assertNotNull(response.getQuestions());
        assertEquals("What is Spring?", response.getQuestions().get(0).getText());
        assertEquals("Framework", response.getQuestions().get(0).getCorrectAnswer());
        assertEquals(quiz.getCreatedAt(), response.getCreatedAt());
    }

    @Test
    void updateEntity_shouldOnlyChangeProvidedFields() {
        Quiz quiz = Quiz.builder()
                .quizId(1)
                .courseId(101)
                .title("Old Title")
                .description("Old Description")
                .timeLimitMinutes(10)
                .passingScore(50)
                .maxAttempts(1)
                .isPublished(false)
                .build();

        UpdateQuizRequest request = new UpdateQuizRequest();
        request.setTitle("New Title");
        request.setPassingScore(80);

        quizMapper.updateEntity(request, quiz);

        assertEquals("New Title", quiz.getTitle());
        assertEquals("Old Description", quiz.getDescription());
        assertEquals(10, quiz.getTimeLimitMinutes());
        assertEquals(80, quiz.getPassingScore());
        assertEquals(1, quiz.getMaxAttempts());
    }
}
