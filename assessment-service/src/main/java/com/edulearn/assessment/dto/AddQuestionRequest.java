package com.edulearn.assessment.dto;

import com.edulearn.assessment.entity.Question;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class AddQuestionRequest {

    @NotBlank(message = "Question text is required")
    private String text;

    @NotNull(message = "Question type is required")
    private Question.QuestionType type;

    private List<String> options;

    @NotBlank(message = "Correct answer is required")
    private String correctAnswer;

    private Integer marks = 1;

    private Integer orderIndex = 0;
}