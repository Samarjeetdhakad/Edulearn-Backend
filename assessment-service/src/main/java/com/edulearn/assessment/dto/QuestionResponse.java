package com.edulearn.assessment.dto;

import com.edulearn.assessment.entity.Question;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class QuestionResponse {

    private Integer questionId;
    private Integer quizId;
    private String text;
    private Question.QuestionType type;
    private List<String> options;
    private String correctAnswer;
    private Integer marks;
    private Integer orderIndex;
}