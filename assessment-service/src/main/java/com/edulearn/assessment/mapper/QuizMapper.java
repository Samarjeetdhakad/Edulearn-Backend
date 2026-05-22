package com.edulearn.assessment.mapper;

import com.edulearn.assessment.dto.CreateQuizRequest;
import com.edulearn.assessment.dto.QuizResponse;
import com.edulearn.assessment.dto.UpdateQuizRequest;
import com.edulearn.assessment.entity.Quiz;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class QuizMapper {

    private final QuestionMapper questionMapper;

    // ─── CreateQuizRequest → Quiz Entity ─────────────────────
    public Quiz toEntity(CreateQuizRequest request) {
        return Quiz.builder()
                .courseId(request.getCourseId())
                .title(request.getTitle())
                .description(request.getDescription())
                .timeLimitMinutes(request.getTimeLimitMinutes() != null
                        ? request.getTimeLimitMinutes() : 0)
                .passingScore(request.getPassingScore() != null
                        ? request.getPassingScore() : 60)
                .maxAttempts(request.getMaxAttempts() != null
                        ? request.getMaxAttempts() : 3)
                .isPublished(false)
                .build();
    }

    // ─── Quiz Entity → QuizResponse ──────────────────────────
    public QuizResponse toResponse(Quiz quiz) {
        return QuizResponse.builder()
                .quizId(quiz.getQuizId())
                .courseId(quiz.getCourseId())
                .title(quiz.getTitle())
                .description(quiz.getDescription())
                .timeLimitMinutes(quiz.getTimeLimitMinutes())
                .passingScore(quiz.getPassingScore())
                .maxAttempts(quiz.getMaxAttempts())
                .isPublished(quiz.getIsPublished())
                .totalQuestions(quiz.getQuestions().size())
                .questions(quiz.getQuestions().stream()
                        .map(questionMapper::toResponse)
                        .collect(Collectors.toList()))
                .createdAt(quiz.getCreatedAt())
                .updatedAt(quiz.getUpdatedAt())
                .build();
    }

    // ─── UpdateQuizRequest → existing Quiz Entity ─────────────
    public void updateEntity(UpdateQuizRequest request, Quiz quiz) {
        if (request.getTitle() != null)
            quiz.setTitle(request.getTitle());
        if (request.getDescription() != null)
            quiz.setDescription(request.getDescription());
        if (request.getTimeLimitMinutes() != null)
            quiz.setTimeLimitMinutes(request.getTimeLimitMinutes());
        if (request.getPassingScore() != null)
            quiz.setPassingScore(request.getPassingScore());
        if (request.getMaxAttempts() != null)
            quiz.setMaxAttempts(request.getMaxAttempts());
    }
}