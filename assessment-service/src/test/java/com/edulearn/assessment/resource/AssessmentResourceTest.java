package com.edulearn.assessment.resource;

import com.edulearn.assessment.dto.AddQuestionRequest;
import com.edulearn.assessment.dto.AttemptDetailResponse;
import com.edulearn.assessment.dto.AttemptResponse;
import com.edulearn.assessment.dto.CreateQuizRequest;
import com.edulearn.assessment.dto.QuestionResponse;
import com.edulearn.assessment.dto.QuizResponse;
import com.edulearn.assessment.dto.StartAttemptResponse;
import com.edulearn.assessment.dto.SubmitAttemptRequest;
import com.edulearn.assessment.dto.UpdateQuizRequest;
import com.edulearn.assessment.entity.Question;
import com.edulearn.assessment.service.AssessmentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AssessmentResourceTest {

    @Mock
    private AssessmentService assessmentService;

    private AssessmentResource assessmentResource;

    @BeforeEach
    void setUp() {
        assessmentResource = new AssessmentResource(assessmentService);
    }

    @Test
    void createQuiz_shouldReturnCreatedResponse() {
        CreateQuizRequest request = new CreateQuizRequest();
        QuizResponse response = QuizResponse.builder().quizId(1).title("Quiz").build();
        when(assessmentService.createQuiz(request)).thenReturn(response);

        ResponseEntity<QuizResponse> entity = assessmentResource.createQuiz(request);

        assertEquals(HttpStatus.CREATED, entity.getStatusCode());
        assertEquals(response, entity.getBody());
    }

    @Test
    void getQuizById_shouldReturnOkResponse() {
        QuizResponse response = QuizResponse.builder().quizId(1).build();
        when(assessmentService.getQuizById(1)).thenReturn(response);

        ResponseEntity<QuizResponse> entity = assessmentResource.getQuizById(1);

        assertEquals(HttpStatus.OK, entity.getStatusCode());
        assertEquals(response, entity.getBody());
    }

    @Test
    void getQuizzesByCourse_shouldReturnQuizList() {
        List<QuizResponse> response = List.of(QuizResponse.builder().quizId(1).build());
        when(assessmentService.getQuizzesByCourse(101)).thenReturn(response);

        ResponseEntity<List<QuizResponse>> entity = assessmentResource.getQuizzesByCourse(101);

        assertEquals(response, entity.getBody());
    }

    @Test
    void updateQuiz_shouldReturnUpdatedQuiz() {
        UpdateQuizRequest request = new UpdateQuizRequest();
        QuizResponse response = QuizResponse.builder().quizId(1).title("Updated").build();
        when(assessmentService.updateQuiz(1, request)).thenReturn(response);

        ResponseEntity<QuizResponse> entity = assessmentResource.updateQuiz(1, request);

        assertEquals(HttpStatus.OK, entity.getStatusCode());
        assertEquals(response, entity.getBody());
    }

    @Test
    void publishQuiz_shouldReturnSuccessMessage() {
        ResponseEntity<Map<String, String>> entity = assessmentResource.publishQuiz(1);

        verify(assessmentService).publishQuiz(1);
        assertEquals("Quiz published successfully", entity.getBody().get("message"));
    }

    @Test
    void unpublishQuiz_shouldReturnSuccessMessage() {
        ResponseEntity<Map<String, String>> entity = assessmentResource.unpublishQuiz(1);

        verify(assessmentService).unpublishQuiz(1);
        assertEquals("Quiz unpublished successfully", entity.getBody().get("message"));
    }

    @Test
    void deleteQuiz_shouldReturnSuccessMessage() {
        ResponseEntity<Map<String, String>> entity = assessmentResource.deleteQuiz(1);

        verify(assessmentService).deleteQuiz(1);
        assertEquals("Quiz deleted successfully", entity.getBody().get("message"));
    }

    @Test
    void addQuestion_shouldReturnCreatedQuestion() {
        AddQuestionRequest request = new AddQuestionRequest();
        QuestionResponse response = QuestionResponse.builder()
                .questionId(1)
                .type(Question.QuestionType.MCQ)
                .build();
        when(assessmentService.addQuestion(1, request)).thenReturn(response);

        ResponseEntity<QuestionResponse> entity = assessmentResource.addQuestion(1, request);

        assertEquals(HttpStatus.CREATED, entity.getStatusCode());
        assertEquals(response, entity.getBody());
    }

    @Test
    void deleteQuestion_shouldReturnSuccessMessage() {
        ResponseEntity<Map<String, String>> entity = assessmentResource.deleteQuestion(10);

        verify(assessmentService).deleteQuestion(10);
        assertEquals("Question deleted successfully", entity.getBody().get("message"));
    }

    @Test
    void startAttempt_shouldReturnCreatedAttempt() {
        StartAttemptResponse response = StartAttemptResponse.builder().attemptId(50).build();
        when(assessmentService.startAttempt(1, 2001)).thenReturn(response);

        ResponseEntity<StartAttemptResponse> entity = assessmentResource.startAttempt(1, 2001);

        assertEquals(HttpStatus.CREATED, entity.getStatusCode());
        assertEquals(response, entity.getBody());
    }

    @Test
    void submitAttempt_shouldReturnAttemptResponse() {
        SubmitAttemptRequest request = new SubmitAttemptRequest();
        AttemptResponse response = AttemptResponse.builder().attemptId(77).build();
        when(assessmentService.submitAttempt(request)).thenReturn(response);

        ResponseEntity<AttemptResponse> entity = assessmentResource.submitAttempt(request);

        assertEquals(response, entity.getBody());
    }

    @Test
    void getAttemptsByStudent_shouldReturnList() {
        List<AttemptResponse> response = List.of(AttemptResponse.builder().attemptId(1).build());
        when(assessmentService.getAttemptsByStudent(2001)).thenReturn(response);

        ResponseEntity<List<AttemptResponse>> entity = assessmentResource.getAttemptsByStudent(2001);

        assertEquals(response, entity.getBody());
    }

    @Test
    void getAttemptsByQuiz_shouldReturnList() {
        List<AttemptResponse> response = List.of(AttemptResponse.builder().attemptId(1).build());
        when(assessmentService.getAttemptsByQuiz(1)).thenReturn(response);

        ResponseEntity<List<AttemptResponse>> entity = assessmentResource.getAttemptsByQuiz(1);

        assertEquals(response, entity.getBody());
    }

    @Test
    void getBestScore_shouldReturnBestAttempt() {
        AttemptResponse response = AttemptResponse.builder().attemptId(1).score(90).build();
        when(assessmentService.getBestScore(2001, 1)).thenReturn(response);

        ResponseEntity<AttemptResponse> entity = assessmentResource.getBestScore(2001, 1);

        assertEquals(response, entity.getBody());
    }

    @Test
    void getAttemptCount_shouldReturnCount() {
        when(assessmentService.getAttemptCount(2001, 1)).thenReturn(3);

        ResponseEntity<Integer> entity = assessmentResource.getAttemptCount(2001, 1);

        assertEquals(3, entity.getBody());
    }

    @Test
    void getAttemptDetails_shouldReturnDetails() {
        AttemptDetailResponse response = AttemptDetailResponse.builder().attemptId(88).build();
        when(assessmentService.getAttemptDetails(88)).thenReturn(response);

        ResponseEntity<AttemptDetailResponse> entity = assessmentResource.getAttemptDetails(88);

        assertEquals(response, entity.getBody());
    }
}
