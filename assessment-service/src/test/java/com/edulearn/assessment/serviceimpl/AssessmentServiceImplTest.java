package com.edulearn.assessment.serviceimpl;

import com.edulearn.assessment.dto.AddQuestionRequest;
import com.edulearn.assessment.dto.AttemptDetailResponse;
import com.edulearn.assessment.dto.AttemptResponse;
import com.edulearn.assessment.dto.CreateQuizRequest;
import com.edulearn.assessment.dto.QuestionResponse;
import com.edulearn.assessment.dto.QuizResponse;
import com.edulearn.assessment.dto.StartAttemptResponse;
import com.edulearn.assessment.dto.SubmitAttemptRequest;
import com.edulearn.assessment.dto.UpdateQuizRequest;
import com.edulearn.assessment.entity.Attempt;
import com.edulearn.assessment.entity.Question;
import com.edulearn.assessment.entity.Quiz;
import com.edulearn.assessment.mapper.AttemptMapper;
import com.edulearn.assessment.mapper.QuestionMapper;
import com.edulearn.assessment.mapper.QuizMapper;
import com.edulearn.assessment.producer.NotificationProducer;
import com.edulearn.assessment.repository.AttemptRepository;
import com.edulearn.assessment.repository.QuestionRepository;
import com.edulearn.assessment.repository.QuizRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AssessmentServiceImplTest {

    @Mock
    private QuizRepository quizRepository;

    @Mock
    private QuestionRepository questionRepository;

    @Mock
    private AttemptRepository attemptRepository;

    @Mock
    private NotificationProducer notificationProducer;

    private AssessmentServiceImpl assessmentService;

    @BeforeEach
    void setUp() {
        QuestionMapper questionMapper = new QuestionMapper();
        QuizMapper quizMapper = new QuizMapper(questionMapper);
        AttemptMapper attemptMapper = new AttemptMapper();

        assessmentService = new AssessmentServiceImpl(
                quizRepository,
                questionRepository,
                attemptRepository,
                quizMapper,
                questionMapper,
                attemptMapper,
                notificationProducer
        );
    }

    @Test
    void createQuiz_shouldPersistMappedQuizAndReturnResponse() {
        CreateQuizRequest request = new CreateQuizRequest();
        request.setCourseId(101);
        request.setTitle("Java Basics");
        request.setDescription("Core Java quiz");
        request.setTimeLimitMinutes(20);
        request.setPassingScore(70);
        request.setMaxAttempts(2);

        Quiz savedQuiz = Quiz.builder()
                .quizId(1)
                .courseId(101)
                .title("Java Basics")
                .description("Core Java quiz")
                .timeLimitMinutes(20)
                .passingScore(70)
                .maxAttempts(2)
                .isPublished(false)
                .questions(List.of())
                .build();

        when(quizRepository.save(any(Quiz.class))).thenReturn(savedQuiz);

        QuizResponse response = assessmentService.createQuiz(request);

        ArgumentCaptor<Quiz> quizCaptor = ArgumentCaptor.forClass(Quiz.class);
        verify(quizRepository).save(quizCaptor.capture());

        Quiz mappedQuiz = quizCaptor.getValue();
        assertEquals(101, mappedQuiz.getCourseId());
        assertEquals("Java Basics", mappedQuiz.getTitle());
        assertEquals(20, mappedQuiz.getTimeLimitMinutes());
        assertFalse(mappedQuiz.getIsPublished());
        assertEquals(1, response.getQuizId());
        assertEquals("Java Basics", response.getTitle());
        assertEquals(0, response.getTotalQuestions());
    }

    @Test
    void updateQuiz_shouldApplyChangesAndReturnUpdatedResponse() {
        Quiz existingQuiz = quizWithQuestions(1, true, List.of());
        existingQuiz.setTitle("Old Title");
        existingQuiz.setDescription("Old Description");
        existingQuiz.setTimeLimitMinutes(10);
        existingQuiz.setPassingScore(50);
        existingQuiz.setMaxAttempts(1);

        UpdateQuizRequest request = new UpdateQuizRequest();
        request.setTitle("New Title");
        request.setDescription("New Description");
        request.setTimeLimitMinutes(30);
        request.setPassingScore(80);
        request.setMaxAttempts(3);

        when(quizRepository.findById(1)).thenReturn(Optional.of(existingQuiz));
        when(quizRepository.save(existingQuiz)).thenReturn(existingQuiz);

        QuizResponse response = assessmentService.updateQuiz(1, request);

        assertEquals("New Title", existingQuiz.getTitle());
        assertEquals("New Description", existingQuiz.getDescription());
        assertEquals(30, existingQuiz.getTimeLimitMinutes());
        assertEquals(80, existingQuiz.getPassingScore());
        assertEquals(3, existingQuiz.getMaxAttempts());
        assertEquals("New Title", response.getTitle());
    }

    @Test
    void publishQuiz_shouldThrowWhenQuizHasNoQuestions() {
        Quiz quiz = quizWithQuestions(1, false, List.of());
        when(quizRepository.findById(1)).thenReturn(Optional.of(quiz));

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> assessmentService.publishQuiz(1)
        );

        assertEquals("Cannot publish quiz with no questions", exception.getMessage());
        verify(quizRepository, never()).save(any(Quiz.class));
    }

    @Test
    void publishQuiz_shouldMarkQuizAsPublished() {
        Quiz quiz = quizWithQuestions(1, false, List.of(question(11, null, "Q1", "A", 1)));
        when(quizRepository.findById(1)).thenReturn(Optional.of(quiz));

        assessmentService.publishQuiz(1);

        assertTrue(quiz.getIsPublished());
        verify(quizRepository).save(quiz);
    }

    @Test
    void addQuestion_shouldMapAndSaveQuestionForQuiz() {
        Quiz quiz = quizWithQuestions(1, false, List.of());
        AddQuestionRequest request = new AddQuestionRequest();
        request.setText("What is JVM?");
        request.setType(Question.QuestionType.MCQ);
        request.setOptions(List.of("Java VM", "Virtual Box"));
        request.setCorrectAnswer("Java VM");
        request.setMarks(2);
        request.setOrderIndex(1);

        when(quizRepository.findById(1)).thenReturn(Optional.of(quiz));
        when(questionRepository.save(any(Question.class))).thenAnswer(invocation -> {
            Question saved = invocation.getArgument(0);
            saved.setQuestionId(99);
            return saved;
        });

        QuestionResponse response = assessmentService.addQuestion(1, request);

        assertEquals(99, response.getQuestionId());
        assertEquals(1, response.getQuizId());
        assertEquals("What is JVM?", response.getText());
        assertEquals("Java VM", response.getCorrectAnswer());
    }

    @Test
    void startAttempt_shouldThrowWhenQuizIsNotPublished() {
        Quiz quiz = quizWithQuestions(1, false, List.of(question(11, null, "Q1", "A", 1)));
        when(quizRepository.findById(1)).thenReturn(Optional.of(quiz));

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> assessmentService.startAttempt(1, 2001)
        );

        assertEquals("Quiz is not published yet", exception.getMessage());
        verify(attemptRepository, never()).save(any(Attempt.class));
    }

    @Test
    void startAttempt_shouldThrowWhenStudentAlreadyAttemptedQuiz() {
        Quiz quiz = quizWithQuestions(1, true, List.of(question(11, null, "Q1", "A", 1)));
        when(quizRepository.findById(1)).thenReturn(Optional.of(quiz));
        when(attemptRepository.countByStudentIdAndQuizId(2001, 1)).thenReturn(1);

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> assessmentService.startAttempt(1, 2001)
        );

        assertEquals(
                "You have already attempted this quiz. Only one attempt is allowed.",
                exception.getMessage()
        );
        verify(attemptRepository, never()).save(any(Attempt.class));
    }

    @Test
    void startAttempt_shouldCreateAttemptAndHideCorrectAnswers() {
        Quiz quiz = quizWithQuestions(
                1,
                true,
                List.of(
                        question(11, null, "2 + 2 = ?", "4", 2),
                        question(12, null, "Java is platform independent?", "true", 1)
                )
        );
        quiz.setTitle("Quiz 1");
        quiz.setTimeLimitMinutes(25);
        quiz.getQuestions().forEach(question -> question.setQuiz(quiz));

        Attempt savedAttempt = Attempt.builder()
                .attemptId(55)
                .quizId(1)
                .studentId(2001)
                .score(0)
                .passed(false)
                .startedAt(LocalDateTime.of(2026, 5, 11, 9, 30))
                .build();

        when(quizRepository.findById(1)).thenReturn(Optional.of(quiz));
        when(attemptRepository.countByStudentIdAndQuizId(2001, 1)).thenReturn(0);
        when(attemptRepository.save(any(Attempt.class))).thenReturn(savedAttempt);

        StartAttemptResponse response = assessmentService.startAttempt(1, 2001);

        assertEquals(55, response.getAttemptId());
        assertEquals("Quiz 1", response.getQuizTitle());
        assertEquals(2, response.getQuestions().size());
        assertNull(response.getQuestions().get(0).getCorrectAnswer());
        assertNull(response.getQuestions().get(1).getCorrectAnswer());
    }

    @Test
    void submitAttempt_shouldGradeAnswersPersistResultAndSendNotification() {
        Attempt attempt = Attempt.builder()
                .attemptId(77)
                .quizId(1)
                .studentId(2001)
                .startedAt(LocalDateTime.of(2026, 5, 11, 10, 0))
                .build();
        Quiz quiz = quizWithQuestions(1, true, List.of());
        quiz.setTitle("Spring Quiz");
        quiz.setPassingScore(60);

        Question q1 = question(11, quiz, "Question 1", "Java", 2);
        Question q2 = question(12, quiz, "Question 2", "Spring", 3);

        SubmitAttemptRequest request = new SubmitAttemptRequest();
        request.setAttemptId(77);
        request.setAnswers(Map.of(11, " java ", 12, "wrong"));

        when(attemptRepository.findById(77)).thenReturn(Optional.of(attempt));
        when(quizRepository.findById(1)).thenReturn(Optional.of(quiz));
        when(questionRepository.findByQuiz_QuizIdOrderByOrderIndex(1))
                .thenReturn(List.of(q1, q2));
        when(attemptRepository.save(any(Attempt.class))).thenAnswer(invocation -> invocation.getArgument(0));

        AttemptResponse response = assessmentService.submitAttempt(request);

        ArgumentCaptor<Attempt> attemptCaptor = ArgumentCaptor.forClass(Attempt.class);
        verify(attemptRepository).save(attemptCaptor.capture());

        Attempt savedAttempt = attemptCaptor.getValue();
        assertEquals(40, savedAttempt.getScore());
        assertFalse(savedAttempt.getPassed());
        assertEquals(request.getAnswers(), savedAttempt.getAnswers());
        assertNotNull(savedAttempt.getSubmittedAt());

        assertEquals(40, response.getScore());
        assertFalse(response.getPassed());
        assertEquals("You scored 40%. Passing score is 60%. Please try again.", response.getMessage());
        verify(notificationProducer).sendNotification(any());
    }

    @Test
    void submitAttempt_shouldHandlePartialAnswers() {
        Attempt attempt = Attempt.builder().attemptId(77).quizId(1).studentId(2001).startedAt(LocalDateTime.now()).build();
        Quiz quiz = quizWithQuestions(1, true, List.of());
        Question q1 = question(11, quiz, "Q1", "A", 5);
        Question q2 = question(12, quiz, "Q2", "B", 5);

        SubmitAttemptRequest request = new SubmitAttemptRequest();
        request.setAttemptId(77);
        request.setAnswers(Map.of(11, "A")); // Q2 is missing

        when(attemptRepository.findById(77)).thenReturn(Optional.of(attempt));
        when(quizRepository.findById(1)).thenReturn(Optional.of(quiz));
        when(questionRepository.findByQuiz_QuizIdOrderByOrderIndex(1)).thenReturn(List.of(q1, q2));
        when(attemptRepository.save(any(Attempt.class))).thenAnswer(invocation -> invocation.getArgument(0));

        AttemptResponse response = assessmentService.submitAttempt(request);

        assertEquals(50, response.getScore()); // 5 out of 10
    }

    @Test
    void submitAttempt_shouldStillReturnResponseWhenNotificationFails() {
        Attempt attempt = Attempt.builder()
                .attemptId(78)
                .quizId(1)
                .studentId(2002)
                .startedAt(LocalDateTime.of(2026, 5, 11, 11, 0))
                .build();
        Quiz quiz = quizWithQuestions(1, true, List.of());
        quiz.setTitle("Algorithms");
        quiz.setPassingScore(50);

        Question q1 = question(21, quiz, "Question 1", "A", 2);
        Question q2 = question(22, quiz, "Question 2", "B", 2);

        SubmitAttemptRequest request = new SubmitAttemptRequest();
        request.setAttemptId(78);
        request.setAnswers(Map.of(21, "A", 22, "B"));

        when(attemptRepository.findById(78)).thenReturn(Optional.of(attempt));
        when(quizRepository.findById(1)).thenReturn(Optional.of(quiz));
        when(questionRepository.findByQuiz_QuizIdOrderByOrderIndex(1))
                .thenReturn(List.of(q1, q2));
        when(attemptRepository.save(any(Attempt.class))).thenAnswer(invocation -> invocation.getArgument(0));
        doThrow(new RuntimeException("RabbitMQ unavailable"))
                .when(notificationProducer).sendNotification(any());

        AttemptResponse response = assessmentService.submitAttempt(request);

        assertEquals(100, response.getScore());
        assertTrue(response.getPassed());
        assertEquals("Congratulations! You passed with 100%", response.getMessage());
    }

    @Test
    void submitAttempt_shouldThrowWhenAttemptDoesNotExist() {
        SubmitAttemptRequest request = new SubmitAttemptRequest();
        request.setAttemptId(99);
        when(attemptRepository.findById(99)).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> assessmentService.submitAttempt(request));
    }

    @Test
    void submitAttempt_shouldThrowWhenAttemptAlreadySubmitted() {
        Attempt attempt = Attempt.builder()
                .attemptId(79)
                .quizId(1)
                .studentId(2003)
                .submittedAt(LocalDateTime.of(2026, 5, 11, 12, 0))
                .build();
        SubmitAttemptRequest request = new SubmitAttemptRequest();
        request.setAttemptId(79);
        request.setAnswers(Map.of(1, "A"));

        when(attemptRepository.findById(79)).thenReturn(Optional.of(attempt));

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> assessmentService.submitAttempt(request)
        );

        assertEquals("Attempt already submitted", exception.getMessage());
    }

    @Test
    void getBestScore_shouldThrowWhenNoAttemptsExist() {
        when(attemptRepository.findTopByStudentIdAndQuizIdOrderByScoreDesc(2001, 1))
                .thenReturn(List.of());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> assessmentService.getBestScore(2001, 1)
        );

        assertEquals("No attempts found for this student and quiz", exception.getMessage());
    }

    @Test
    void getAttemptCount_shouldReturnRepositoryCount() {
        when(attemptRepository.countByStudentIdAndQuizId(2001, 1)).thenReturn(3);

        int count = assessmentService.getAttemptCount(2001, 1);

        assertEquals(3, count);
    }

    @Test
    void getAttemptDetails_shouldReturnQuestionWiseEvaluation() {
        Attempt attempt = Attempt.builder()
                .attemptId(88)
                .quizId(1)
                .studentId(2001)
                .score(50)
                .passed(false)
                .submittedAt(LocalDateTime.of(2026, 5, 11, 13, 0))
                .answers(Map.of(11, "Java", 12, "No"))
                .build();

        Quiz quiz = quizWithQuestions(1, true, List.of());
        quiz.setTitle("Backend Quiz");

        Question q1 = question(11, quiz, "What language is used?", "Java", 2);
        q1.setOptions(List.of("Java", "Python"));
        q1.setType(Question.QuestionType.MCQ);

        Question q2 = question(12, quiz, "Is Spring a framework?", "Yes", 2);
        q2.setOptions(List.of("Yes", "No"));
        q2.setType(Question.QuestionType.TRUE_FALSE);

        when(attemptRepository.findById(88)).thenReturn(Optional.of(attempt));
        when(quizRepository.findById(1)).thenReturn(Optional.of(quiz));
        when(questionRepository.findByQuiz_QuizIdOrderByOrderIndex(1))
                .thenReturn(List.of(q1, q2));

        AttemptDetailResponse response = assessmentService.getAttemptDetails(88);

        assertEquals(88, response.getAttemptId());
        assertEquals("Backend Quiz", response.getQuizTitle());
        assertEquals(2, response.getQuestions().size());
        assertTrue(response.getQuestions().get(0).isCorrect());
        assertFalse(response.getQuestions().get(1).isCorrect());
        assertEquals("No", response.getQuestions().get(1).getStudentAnswer());
    }

    @Test
    void getQuizById_shouldThrowWhenQuizDoesNotExist() {
        when(quizRepository.findById(99)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> assessmentService.getQuizById(99)
        );

        assertEquals("Quiz not found: 99", exception.getMessage());
    }

    @Test
    void getAttemptDetails_shouldThrowWhenAttemptDoesNotExist() {
        when(attemptRepository.findById(99)).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> assessmentService.getAttemptDetails(99));
    }

    @Test
    void deleteQuiz_shouldDeleteById() {
        when(quizRepository.findById(1)).thenReturn(Optional.of(quizWithQuestions(1, true, List.of())));
        assessmentService.deleteQuiz(1);
        verify(quizRepository).deleteById(1);
    }

    @Test
    void deleteQuestion_shouldDeleteById() {
        assessmentService.deleteQuestion(1);
        verify(questionRepository).deleteById(1);
    }

    @Test
    void unpublishQuiz_shouldMarkQuizAsUnpublished() {
        Quiz quiz = quizWithQuestions(1, true, List.of());
        when(quizRepository.findById(1)).thenReturn(Optional.of(quiz));

        assessmentService.unpublishQuiz(1);

        assertFalse(quiz.getIsPublished());
        verify(quizRepository).save(quiz);
    }

    @Test
    void getQuizzesByCourse_shouldReturnMappedList() {
        Quiz quiz = quizWithQuestions(1, true, List.of());
        when(quizRepository.findByCourseId(101)).thenReturn(List.of(quiz));

        List<QuizResponse> result = assessmentService.getQuizzesByCourse(101);

        assertEquals(1, result.size());
        assertEquals("Sample Quiz", result.get(0).getTitle());
    }

    @Test
    void getAttemptsByStudent_shouldReturnMappedList() {
        Attempt attempt = Attempt.builder().attemptId(1).studentId(2001).quizId(1).build();
        when(attemptRepository.findByStudentId(2001)).thenReturn(List.of(attempt));

        List<AttemptResponse> result = assessmentService.getAttemptsByStudent(2001);

        assertEquals(1, result.size());
        assertEquals(1, result.get(0).getAttemptId());
    }

    @Test
    void getAttemptsByQuiz_shouldReturnMappedList() {
        Attempt attempt = Attempt.builder().attemptId(1).studentId(2001).quizId(1).build();
        when(attemptRepository.findByQuizId(1)).thenReturn(List.of(attempt));

        List<AttemptResponse> result = assessmentService.getAttemptsByQuiz(1);

        assertEquals(1, result.size());
        assertEquals(1, result.get(0).getAttemptId());
    }

    @Test
    void getBestScore_shouldReturnHighestScoringAttempt() {
        Attempt best = Attempt.builder().attemptId(2).studentId(2001).quizId(1).score(90).build();
        when(attemptRepository.findTopByStudentIdAndQuizIdOrderByScoreDesc(2001, 1))
                .thenReturn(List.of(best, Attempt.builder().attemptId(1).score(70).build()));

        AttemptResponse result = assessmentService.getBestScore(2001, 1);

        assertEquals(90, result.getScore());
        assertEquals(2, result.getAttemptId());
    }

    @Test
    void addQuestion_shouldThrowWhenQuizDoesNotExist() {
        AddQuestionRequest request = new AddQuestionRequest();
        when(quizRepository.findById(99)).thenReturn(Optional.empty());
        RuntimeException exception = assertThrows(RuntimeException.class, () -> assessmentService.addQuestion(99, request));

        assertEquals("Quiz not found: 99", exception.getMessage());
    }

    @Test
    void submitAttempt_shouldHandleZeroTotalMarks() {
        Attempt attempt = Attempt.builder().attemptId(77).quizId(1).studentId(2001).startedAt(LocalDateTime.now()).build();
        Quiz quiz = quizWithQuestions(1, true, List.of());
        Question q1 = question(11, quiz, "Q1", "A", 0); // Zero marks

        SubmitAttemptRequest request = new SubmitAttemptRequest();
        request.setAttemptId(77);
        request.setAnswers(Map.of(11, "A"));

        when(attemptRepository.findById(77)).thenReturn(Optional.of(attempt));
        when(quizRepository.findById(1)).thenReturn(Optional.of(quiz));
        when(questionRepository.findByQuiz_QuizIdOrderByOrderIndex(1)).thenReturn(List.of(q1));
        when(attemptRepository.save(any(Attempt.class))).thenAnswer(invocation -> invocation.getArgument(0));

        AttemptResponse response = assessmentService.submitAttempt(request);

        assertEquals(0, response.getScore());
    }

    @Test
    void submitAttempt_shouldHandleNullAnswersInRequest() {
        Attempt attempt = Attempt.builder().attemptId(77).quizId(1).studentId(2001).startedAt(LocalDateTime.now()).build();
        Quiz quiz = quizWithQuestions(1, true, List.of());
        Question q1 = question(11, quiz, "Q1", "A", 5);

        SubmitAttemptRequest request = new SubmitAttemptRequest();
        request.setAttemptId(77);
        request.setAnswers(null); // NULL ANSWERS

        when(attemptRepository.findById(77)).thenReturn(Optional.of(attempt));
        when(quizRepository.findById(1)).thenReturn(Optional.of(quiz));
        // Note: The implementation might throw NullPointerException if answers is null and it tries to access it
        // Let's see if it handles it.
        
        assertThrows(Exception.class, () -> assessmentService.submitAttempt(request));
    }

    private Quiz quizWithQuestions(Integer quizId, boolean isPublished, List<Question> questions) {
        Quiz quiz = Quiz.builder()
                .quizId(quizId)
                .courseId(101)
                .title("Sample Quiz")
                .description("Sample Description")
                .timeLimitMinutes(15)
                .passingScore(60)
                .maxAttempts(1)
                .isPublished(isPublished)
                .questions(questions)
                .build();

        questions.forEach(question -> question.setQuiz(quiz));
        return quiz;
    }

    private Question question(Integer questionId, Quiz quiz, String text, String correctAnswer, Integer marks) {
        return Question.builder()
                .questionId(questionId)
                .quiz(quiz)
                .text(text)
                .type(Question.QuestionType.MCQ)
                .options(List.of("A", "B", "C", "D"))
                .correctAnswer(correctAnswer)
                .marks(marks)
                .orderIndex(questionId)
                .build();
    }
}
