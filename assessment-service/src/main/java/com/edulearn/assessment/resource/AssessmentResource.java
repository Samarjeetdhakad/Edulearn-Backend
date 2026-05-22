package com.edulearn.assessment.resource;

import com.edulearn.assessment.dto.*;
import com.edulearn.assessment.service.AssessmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/v1")
@RequiredArgsConstructor
public class AssessmentResource {

    private final AssessmentService assessmentService;

    // ── QUIZ ENDPOINTS ────────────────────────────────────────

    // POST /v1/quizzes
    @PostMapping("/quizzes")
    public ResponseEntity<QuizResponse> createQuiz(
            @Valid @RequestBody CreateQuizRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(assessmentService.createQuiz(request));
    }

    // GET /v1/quizzes/{quizId}
    @GetMapping("/quizzes/{quizId}")
    public ResponseEntity<QuizResponse> getQuizById(
            @PathVariable Integer quizId) {
        return ResponseEntity.ok(assessmentService.getQuizById(quizId));
    }

    // GET /v1/quizzes/course/{courseId}
    @GetMapping("/quizzes/course/{courseId}")
    public ResponseEntity<List<QuizResponse>> getQuizzesByCourse(
            @PathVariable Integer courseId) {
        return ResponseEntity.ok(
                assessmentService.getQuizzesByCourse(courseId));
    }

    // PUT /v1/quizzes/{quizId}
    @PutMapping("/quizzes/{quizId}")
    public ResponseEntity<QuizResponse> updateQuiz(
            @PathVariable Integer quizId,
            @Valid @RequestBody UpdateQuizRequest request) {
        return ResponseEntity.ok(
                assessmentService.updateQuiz(quizId, request));
    }

    // PUT /v1/quizzes/{quizId}/publish
    @PutMapping("/quizzes/{quizId}/publish")
    public ResponseEntity<Map<String, String>> publishQuiz(
            @PathVariable Integer quizId) {
        assessmentService.publishQuiz(quizId);
        return ResponseEntity.ok(
                Map.of("message", "Quiz published successfully"));
    }

    // PUT /v1/quizzes/{quizId}/unpublish
    @PutMapping("/quizzes/{quizId}/unpublish")
    public ResponseEntity<Map<String, String>> unpublishQuiz(
            @PathVariable Integer quizId) {
        assessmentService.unpublishQuiz(quizId);
        return ResponseEntity.ok(
                Map.of("message", "Quiz unpublished successfully"));
    }

    // DELETE /v1/quizzes/{quizId}
    @DeleteMapping("/quizzes/{quizId}")
    public ResponseEntity<Map<String, String>> deleteQuiz(
            @PathVariable Integer quizId) {
        assessmentService.deleteQuiz(quizId);
        return ResponseEntity.ok(
                Map.of("message", "Quiz deleted successfully"));
    }

    // ── QUESTION ENDPOINTS ────────────────────────────────────

    // POST /v1/quizzes/{quizId}/questions
    @PostMapping("/quizzes/{quizId}/questions")
    public ResponseEntity<QuestionResponse> addQuestion(
            @PathVariable Integer quizId,
            @Valid @RequestBody AddQuestionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(assessmentService.addQuestion(quizId, request));
    }

    // DELETE /v1/questions/{questionId}
    @DeleteMapping("/questions/{questionId}")
    public ResponseEntity<Map<String, String>> deleteQuestion(
            @PathVariable Integer questionId) {
        assessmentService.deleteQuestion(questionId);
        return ResponseEntity.ok(
                Map.of("message", "Question deleted successfully"));
    }

    // ── ATTEMPT ENDPOINTS ─────────────────────────────────────

    // POST /v1/attempts/start?quizId=1&studentId=1
    @PostMapping("/attempts/start")
    public ResponseEntity<StartAttemptResponse> startAttempt(
            @RequestParam Integer quizId,
            @RequestParam Integer studentId) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(assessmentService.startAttempt(quizId, studentId));
    }

    // POST /v1/attempts/submit
    @PostMapping("/attempts/submit")
    public ResponseEntity<AttemptResponse> submitAttempt(
            @Valid @RequestBody SubmitAttemptRequest request) {
        return ResponseEntity.ok(assessmentService.submitAttempt(request));
    }

    // GET /v1/attempts/student/{studentId}
    @GetMapping("/attempts/student/{studentId}")
    public ResponseEntity<List<AttemptResponse>> getAttemptsByStudent(
            @PathVariable Integer studentId) {
        return ResponseEntity.ok(
                assessmentService.getAttemptsByStudent(studentId));
    }

    // GET /v1/attempts/quiz/{quizId}
    @GetMapping("/attempts/quiz/{quizId}")
    public ResponseEntity<List<AttemptResponse>> getAttemptsByQuiz(
            @PathVariable Integer quizId) {
        return ResponseEntity.ok(
                assessmentService.getAttemptsByQuiz(quizId));
    }

    // GET /v1/attempts/best?studentId=1&quizId=1
    @GetMapping("/attempts/best")
    public ResponseEntity<AttemptResponse> getBestScore(
            @RequestParam Integer studentId,
            @RequestParam Integer quizId) {
        return ResponseEntity.ok(
                assessmentService.getBestScore(studentId, quizId));
    }

    // GET /v1/attempts/count?studentId=1&quizId=1
    @GetMapping("/attempts/count")
    public ResponseEntity<Integer> getAttemptCount(
            @RequestParam Integer studentId,
            @RequestParam Integer quizId) {
        return ResponseEntity.ok(
                assessmentService.getAttemptCount(studentId, quizId));
    }

    // GET /v1/attempts/{attemptId}/details
    @GetMapping("/attempts/{attemptId}/details")
    public ResponseEntity<AttemptDetailResponse> getAttemptDetails(
            @PathVariable Integer attemptId) {
        return ResponseEntity.ok(assessmentService.getAttemptDetails(attemptId));
    }
}