package com.edulearn.assessment.service;

import com.edulearn.assessment.dto.*;

import java.util.List;

public interface AssessmentService {

    // ── Quiz ──────────────────────────────────────────────────
    QuizResponse createQuiz(CreateQuizRequest request);

    QuizResponse getQuizById(Integer quizId);

    List<QuizResponse> getQuizzesByCourse(Integer courseId);

    QuizResponse updateQuiz(Integer quizId, UpdateQuizRequest request);

    void publishQuiz(Integer quizId);

    void unpublishQuiz(Integer quizId);

    void deleteQuiz(Integer quizId);

    // ── Question ──────────────────────────────────────────────
    QuestionResponse addQuestion(Integer quizId, AddQuestionRequest request);

    void deleteQuestion(Integer questionId);

    // ── Attempt ───────────────────────────────────────────────
    StartAttemptResponse startAttempt(Integer quizId, Integer studentId);

    AttemptResponse submitAttempt(SubmitAttemptRequest request);

    List<AttemptResponse> getAttemptsByStudent(Integer studentId);

    List<AttemptResponse> getAttemptsByQuiz(Integer quizId);

    AttemptResponse getBestScore(Integer studentId, Integer quizId);

    int getAttemptCount(Integer studentId, Integer quizId);

    AttemptDetailResponse getAttemptDetails(Integer attemptId);
}