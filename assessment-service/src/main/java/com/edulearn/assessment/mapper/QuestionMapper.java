package com.edulearn.assessment.mapper;

import com.edulearn.assessment.dto.AddQuestionRequest;
import com.edulearn.assessment.dto.QuestionResponse;
import com.edulearn.assessment.entity.Question;
import com.edulearn.assessment.entity.Quiz;
import org.springframework.stereotype.Component;

@Component
public class QuestionMapper {

    // ─── AddQuestionRequest → Question Entity ────────────────
    public Question toEntity(AddQuestionRequest request, Quiz quiz) {
        return Question.builder()
                .quiz(quiz)
                .text(request.getText())
                .type(request.getType())
                .options(request.getOptions())
                .correctAnswer(request.getCorrectAnswer())
                .marks(request.getMarks() != null ? request.getMarks() : 1)
                .orderIndex(request.getOrderIndex() != null
                        ? request.getOrderIndex() : 0)
                .build();
    }

    // ─── Question Entity → QuestionResponse ──────────────────
    // NOTE: correctAnswer is included here for instructor view
    public QuestionResponse toResponse(Question question) {
        return QuestionResponse.builder()
                .questionId(question.getQuestionId())
                .quizId(question.getQuiz().getQuizId())
                .text(question.getText())
                .type(question.getType())
                .options(question.getOptions())
                .correctAnswer(question.getCorrectAnswer())
                .marks(question.getMarks())
                .orderIndex(question.getOrderIndex())
                .build();
    }

    // ─── Question → QuestionResponse WITHOUT correctAnswer ───
    // Used when sending questions to student during attempt
    public QuestionResponse toStudentResponse(Question question) {
        return QuestionResponse.builder()
                .questionId(question.getQuestionId())
                .quizId(question.getQuiz().getQuizId())
                .text(question.getText())
                .type(question.getType())
                .options(question.getOptions())
                .correctAnswer(null) // hidden from student
                .marks(question.getMarks())
                .orderIndex(question.getOrderIndex())
                .build();
    }
}