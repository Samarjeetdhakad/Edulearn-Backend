package com.edulearn.assessment.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "quizzes")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Quiz {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer quizId;

    // References courseId from course-service
    @NotNull
    @Column(nullable = false)
    private Integer courseId;

    @NotBlank
    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    // Time limit in minutes — 0 means no limit
    @Builder.Default
    private Integer timeLimitMinutes = 0;

    // Minimum score to pass (percentage)
    @Builder.Default
    private Integer passingScore = 60;

    // Max number of attempts allowed per student
    @Builder.Default
    private Integer maxAttempts = 3;

    @Builder.Default
    private Boolean isPublished = false;

    // Questions belonging to this quiz
    @OneToMany(mappedBy = "quiz",
               cascade = CascadeType.ALL,
               orphanRemoval = true,
               fetch = FetchType.LAZY)
    @Builder.Default
    private List<Question> questions = new ArrayList<>();

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;
}