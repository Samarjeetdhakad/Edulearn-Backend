package com.edulearn.assessment.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Entity
@Table(name = "attempts")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Attempt {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer attemptId;

    // References quizId
    @Column(nullable = false)
    private Integer quizId;

    // References userId from auth-service
    @Column(nullable = false)
    private Integer studentId;

    @Builder.Default
    private Integer score = 0;

    @Builder.Default
    private Boolean passed = false;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime startedAt;

    private LocalDateTime submittedAt;

    // questionId → studentAnswer
    @ElementCollection
    @CollectionTable(name = "attempt_answers",
                     joinColumns = @JoinColumn(name = "attempt_id"))
    @MapKeyColumn(name = "question_id")
    @Column(name = "student_answer")
    @Builder.Default
    private Map<Integer, String> answers = new HashMap<>();
}