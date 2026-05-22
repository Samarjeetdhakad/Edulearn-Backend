package com.edulearn.assessment.serviceimpl;

import com.edulearn.assessment.dto.*;
import com.edulearn.assessment.entity.Attempt;
import com.edulearn.assessment.entity.Question;
import com.edulearn.assessment.entity.Quiz;
import com.edulearn.assessment.mapper.AttemptMapper;
import com.edulearn.assessment.mapper.QuestionMapper;
import com.edulearn.assessment.mapper.QuizMapper;
import com.edulearn.assessment.repository.AttemptRepository;
import com.edulearn.assessment.repository.QuestionRepository;
import com.edulearn.assessment.repository.QuizRepository;
import com.edulearn.assessment.service.AssessmentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AssessmentServiceImpl implements AssessmentService {

    private final QuizRepository quizRepository;
    private final QuestionRepository questionRepository;
    private final AttemptRepository attemptRepository;
    private final QuizMapper quizMapper;
    private final QuestionMapper questionMapper;
    private final AttemptMapper attemptMapper;
    private final com.edulearn.assessment.producer.NotificationProducer notificationProducer;

    // ─── CREATE QUIZ ─────────────────────────────────────────
    @Override
    @Transactional
    public QuizResponse createQuiz(CreateQuizRequest request) {
        Quiz quiz = quizMapper.toEntity(request);
        Quiz saved = quizRepository.save(quiz);
        log.info("Quiz created: {} for courseId: {}",
                saved.getQuizId(), saved.getCourseId());
        return quizMapper.toResponse(saved);
    }

    // ─── GET QUIZ BY ID ──────────────────────────────────────
    @Override
    public QuizResponse getQuizById(Integer quizId) {
        Quiz quiz = findQuizOrThrow(quizId);
        return quizMapper.toResponse(quiz);
    }

    // ─── GET QUIZZES BY COURSE ───────────────────────────────
    @Override
    public List<QuizResponse> getQuizzesByCourse(Integer courseId) {
        return quizRepository.findByCourseId(courseId)
                .stream()
                .map(quizMapper::toResponse)
                .collect(Collectors.toList());
    }

    // ─── UPDATE QUIZ ─────────────────────────────────────────
    @Override
    @Transactional
    public QuizResponse updateQuiz(Integer quizId, UpdateQuizRequest request) {
        Quiz quiz = findQuizOrThrow(quizId);
        quizMapper.updateEntity(request, quiz);
        Quiz updated = quizRepository.save(quiz);
        log.info("Quiz updated: {}", quizId);
        return quizMapper.toResponse(updated);
    }

    // ─── PUBLISH QUIZ ────────────────────────────────────────
    @Override
    @Transactional
    public void publishQuiz(Integer quizId) {
        Quiz quiz = findQuizOrThrow(quizId);
        if (quiz.getQuestions().isEmpty()) {
            throw new RuntimeException(
                    "Cannot publish quiz with no questions");
        }
        quiz.setIsPublished(true);
        quizRepository.save(quiz);
        log.info("Quiz published: {}", quizId);
    }

    // ─── UNPUBLISH QUIZ ──────────────────────────────────────
    @Override
    @Transactional
    public void unpublishQuiz(Integer quizId) {
        Quiz quiz = findQuizOrThrow(quizId);
        quiz.setIsPublished(false);
        quizRepository.save(quiz);
        log.info("Quiz unpublished: {}", quizId);
    }

    // ─── DELETE QUIZ ─────────────────────────────────────────
    @Override
    @Transactional
    public void deleteQuiz(Integer quizId) {
        findQuizOrThrow(quizId);
        quizRepository.deleteById(quizId);
        log.info("Quiz deleted: {}", quizId);
    }

    // ─── ADD QUESTION ────────────────────────────────────────
    @Override
    @Transactional
    public QuestionResponse addQuestion(Integer quizId,
                                         AddQuestionRequest request) {
        Quiz quiz = findQuizOrThrow(quizId);
        Question question = questionMapper.toEntity(request, quiz);
        Question saved = questionRepository.save(question);
        log.info("Question added to quizId: {}", quizId);
        return questionMapper.toResponse(saved);
    }

    // ─── DELETE QUESTION ─────────────────────────────────────
    @Override
    @Transactional
    public void deleteQuestion(Integer questionId) {
        questionRepository.deleteById(questionId);
        log.info("Question deleted: {}", questionId);
    }

    // ─── START ATTEMPT ───────────────────────────────────────
    @Override
    @Transactional
    public StartAttemptResponse startAttempt(Integer quizId,
                                              Integer studentId) {
        Quiz quiz = findQuizOrThrow(quizId);

        if (!quiz.getIsPublished()) {
            throw new RuntimeException("Quiz is not published yet");
        }

        // Check if student has already attempted this quiz (Single Attempt Policy)
        int attemptCount = attemptRepository.countByStudentIdAndQuizId(studentId, quizId);
        if (attemptCount >= 1) {
            throw new RuntimeException("You have already attempted this quiz. Only one attempt is allowed.");
        }

        // Create new attempt
        Attempt attempt = Attempt.builder()
                .quizId(quizId)
                .studentId(studentId)
                .score(0)
                .passed(false)
                .build();
        Attempt saved = attemptRepository.save(attempt);

        log.info("Attempt started: {} for student: {} on quiz: {}",
                saved.getAttemptId(), studentId, quizId);

        // Return questions WITHOUT correct answers
        List<QuestionResponse> studentQuestions = quiz.getQuestions()
                .stream()
                .map(questionMapper::toStudentResponse)
                .collect(Collectors.toList());

        return StartAttemptResponse.builder()
                .attemptId(saved.getAttemptId())
                .quizId(quizId)
                .studentId(studentId)
                .quizTitle(quiz.getTitle())
                .timeLimitMinutes(quiz.getTimeLimitMinutes())
                .startedAt(saved.getStartedAt())
                .questions(studentQuestions)
                .build();
    }

    // ─── SUBMIT ATTEMPT (AUTO-GRADE) ─────────────────────────
    @Override
    @Transactional
    public AttemptResponse submitAttempt(SubmitAttemptRequest request) {
        Attempt attempt = attemptRepository
                .findById(request.getAttemptId())
                .orElseThrow(() -> new RuntimeException(
                        "Attempt not found: " + request.getAttemptId()));

        if (attempt.getSubmittedAt() != null) {
            throw new RuntimeException("Attempt already submitted");
        }

        Quiz quiz = findQuizOrThrow(attempt.getQuizId());
        List<Question> questions = questionRepository
                .findByQuiz_QuizIdOrderByOrderIndex(quiz.getQuizId());

        // ── Auto-grading ──────────────────────────────────────
        int totalMarks = questions.stream()
                .mapToInt(Question::getMarks).sum();
        int earnedMarks = 0;

        Map<Integer, String> studentAnswers = request.getAnswers();

        for (Question q : questions) {
            String studentAnswer = studentAnswers.get(q.getQuestionId());
            if (studentAnswer != null
                    && studentAnswer.trim()
                        .equalsIgnoreCase(q.getCorrectAnswer().trim())) {
                earnedMarks += q.getMarks();
            }
        }

        int scorePercent = totalMarks > 0
                ? (earnedMarks * 100) / totalMarks : 0;
        boolean passed = scorePercent >= quiz.getPassingScore();

        // Save result
        attempt.setAnswers(studentAnswers);
        attempt.setScore(scorePercent);
        attempt.setPassed(passed);
        attempt.setSubmittedAt(LocalDateTime.now());
        Attempt saved = attemptRepository.save(attempt);

        log.info("Attempt {} submitted. Score: {}% | Passed: {}",
                attempt.getAttemptId(), scorePercent, passed);

        // Send Notification (Asynchronous via RabbitMQ)
        try {
            notificationProducer.sendNotification(com.edulearn.assessment.dto.SendNotificationRequest.builder()
                    .userId(attempt.getStudentId())
                    .type("QUIZ")
                    .title("Quiz Completed")
                    .message("You completed the quiz: " + quiz.getTitle() + " with a score of " + scorePercent + "%.")
                    .relatedEntityId(quiz.getQuizId())
                    .relatedEntityType("QUIZ")
                    .build());
        } catch (Exception e) {
            log.error("Failed to send quiz notification: {}", e.getMessage());
        }

        String message = passed
                ? "Congratulations! You passed with " + scorePercent + "%"
                : "You scored " + scorePercent + "%. Passing score is "
                  + quiz.getPassingScore() + "%. Please try again.";

        return attemptMapper.toResponse(saved, message);
    }

    // ─── GET ATTEMPTS BY STUDENT ─────────────────────────────
    @Override
    public List<AttemptResponse> getAttemptsByStudent(Integer studentId) {
        return attemptRepository.findByStudentId(studentId)
                .stream()
                .map(a -> attemptMapper.toResponse(a, null))
                .collect(Collectors.toList());
    }

    // ─── GET ATTEMPTS BY QUIZ ────────────────────────────────
    @Override
    public List<AttemptResponse> getAttemptsByQuiz(Integer quizId) {
        return attemptRepository.findByQuizId(quizId)
                .stream()
                .map(a -> attemptMapper.toResponse(a, null))
                .collect(Collectors.toList());
    }

    // ─── GET BEST SCORE ──────────────────────────────────────
    @Override
    public AttemptResponse getBestScore(Integer studentId, Integer quizId) {
        return attemptRepository
                .findTopByStudentIdAndQuizIdOrderByScoreDesc(
                        studentId, quizId)
                .stream()
                .findFirst()
                .map(a -> attemptMapper.toResponse(a, null))
                .orElseThrow(() -> new RuntimeException(
                        "No attempts found for this student and quiz"));
    }

    // ─── GET ATTEMPT COUNT ───────────────────────────────────
    @Override
    public int getAttemptCount(Integer studentId, Integer quizId) {
        return attemptRepository
                .countByStudentIdAndQuizId(studentId, quizId);
    }

    @Override
    public AttemptDetailResponse getAttemptDetails(Integer attemptId) {
        Attempt attempt = attemptRepository.findById(attemptId)
                .orElseThrow(() -> new RuntimeException("Attempt not found: " + attemptId));
        
        Quiz quiz = findQuizOrThrow(attempt.getQuizId());
        List<Question> questions = questionRepository.findByQuiz_QuizIdOrderByOrderIndex(quiz.getQuizId());
        
        List<AttemptDetailResponse.QuestionDetail> questionDetails = questions.stream()
                .map(q -> {
                    String studentAns = attempt.getAnswers().get(q.getQuestionId());
                    boolean correct = studentAns != null && studentAns.trim().equalsIgnoreCase(q.getCorrectAnswer().trim());
                    
                    return AttemptDetailResponse.QuestionDetail.builder()
                            .questionId(q.getQuestionId())
                            .text(q.getText())
                            .type(q.getType().name())
                            .options(q.getOptions())
                            .correctAnswer(q.getCorrectAnswer())
                            .studentAnswer(studentAns)
                            .isCorrect(correct)
                            .marks(q.getMarks())
                            .build();
                })
                .collect(Collectors.toList());

        return AttemptDetailResponse.builder()
                .attemptId(attempt.getAttemptId())
                .quizId(quiz.getQuizId())
                .quizTitle(quiz.getTitle())
                .score(attempt.getScore())
                .passed(attempt.getPassed())
                .submittedAt(attempt.getSubmittedAt())
                .studentAnswers(attempt.getAnswers())
                .questions(questionDetails)
                .build();
    }

    // ─── PRIVATE HELPER ──────────────────────────────────────
    private Quiz findQuizOrThrow(Integer quizId) {
        return quizRepository.findById(quizId)
                .orElseThrow(() -> new RuntimeException(
                        "Quiz not found: " + quizId));
    }
}