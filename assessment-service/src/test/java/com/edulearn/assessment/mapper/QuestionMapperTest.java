package com.edulearn.assessment.mapper;

import com.edulearn.assessment.dto.AddQuestionRequest;
import com.edulearn.assessment.dto.QuestionResponse;
import com.edulearn.assessment.entity.Question;
import com.edulearn.assessment.entity.Quiz;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class QuestionMapperTest {

    private QuestionMapper questionMapper;

    @BeforeEach
    void setUp() {
        questionMapper = new QuestionMapper();
    }

    @Test
    void toEntity_shouldMapRequestAndApplyDefaults() {
        Quiz quiz = Quiz.builder().quizId(1).build();
        AddQuestionRequest request = new AddQuestionRequest();
        request.setText("2 + 2 = ?");
        request.setType(Question.QuestionType.MCQ);
        request.setOptions(List.of("3", "4"));
        request.setCorrectAnswer("4");
        request.setMarks(null);
        request.setOrderIndex(null);

        Question question = questionMapper.toEntity(request, quiz);

        assertEquals(quiz, question.getQuiz());
        assertEquals("2 + 2 = ?", question.getText());
        assertEquals(Question.QuestionType.MCQ, question.getType());
        assertEquals(List.of("3", "4"), question.getOptions());
        assertEquals("4", question.getCorrectAnswer());
        assertEquals(1, question.getMarks());
        assertEquals(0, question.getOrderIndex());
    }

    @Test
    void toResponse_shouldExposeCorrectAnswerForInstructorView() {
        Quiz quiz = Quiz.builder().quizId(1).build();
        Question question = Question.builder()
                .questionId(11)
                .quiz(quiz)
                .text("What is JVM?")
                .type(Question.QuestionType.MCQ)
                .options(List.of("Java VM", "VirtualBox"))
                .correctAnswer("Java VM")
                .marks(2)
                .orderIndex(1)
                .build();

        QuestionResponse response = questionMapper.toResponse(question);

        assertEquals(11, response.getQuestionId());
        assertEquals(1, response.getQuizId());
        assertEquals("Java VM", response.getCorrectAnswer());
    }

    @Test
    void toStudentResponse_shouldHideCorrectAnswer() {
        Quiz quiz = Quiz.builder().quizId(1).build();
        Question question = Question.builder()
                .questionId(12)
                .quiz(quiz)
                .text("Java is platform independent?")
                .type(Question.QuestionType.TRUE_FALSE)
                .options(List.of("True", "False"))
                .correctAnswer("True")
                .marks(1)
                .orderIndex(2)
                .build();

        QuestionResponse response = questionMapper.toStudentResponse(question);

        assertEquals(12, response.getQuestionId());
        assertNull(response.getCorrectAnswer());
        assertEquals(Question.QuestionType.TRUE_FALSE, response.getType());
    }
}
