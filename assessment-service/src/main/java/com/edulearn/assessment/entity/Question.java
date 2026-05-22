package com.edulearn.assessment.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "questions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Question {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer questionId;

    @com.fasterxml.jackson.annotation.JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "quiz_id", nullable = false)
    private Quiz quiz;

    @NotBlank
    @Column(nullable = false, columnDefinition = "TEXT")
    private String text;

    // MCQ or TRUE_FALSE
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private QuestionType type = QuestionType.MCQ;

    // Answer choices stored as JSON array in DB
    @ElementCollection
    @CollectionTable(name = "question_options",
                     joinColumns = @JoinColumn(name = "question_id"))
    @Column(name = "option_text")
    @Builder.Default
    private List<String> options = new ArrayList<>();

    @Column(nullable = false)
    private String correctAnswer;

    // Marks this question carries
    @Builder.Default
    private Integer marks = 1;

    // Display order within quiz
    @Builder.Default
    private Integer orderIndex = 0;

    public enum QuestionType {
        MCQ, TRUE_FALSE
    }
}