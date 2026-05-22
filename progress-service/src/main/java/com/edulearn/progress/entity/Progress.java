package com.edulearn.progress.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(
    name = "progress",
    uniqueConstraints = @UniqueConstraint(
        columnNames = {"student_id", "lesson_id"}
    )
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Progress {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer progressId;

    // References userId from auth-service
    @Column(name = "student_id", nullable = false)
    private Integer studentId;

    // References courseId from course-service
    @Column(name = "course_id", nullable = false)
    private Integer courseId;

    // References lessonId from lesson-service
    @Column(name = "lesson_id", nullable = false)
    private Integer lessonId;

    // How many seconds the student has watched
    @Builder.Default
    private Integer watchedSeconds = 0;

    @Builder.Default
    private Boolean isCompleted = false;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime lastAccessedAt;

    private LocalDateTime completedAt;
}