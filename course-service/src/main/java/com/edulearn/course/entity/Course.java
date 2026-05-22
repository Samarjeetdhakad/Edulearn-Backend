package com.edulearn.course.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "courses")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Course {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer courseId;

    @NotBlank
    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @NotBlank
    @Column(nullable = false)
    private String category;

    // BEGINNER / INTERMEDIATE / ADVANCED
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private Level level = Level.BEGINNER;

    @PositiveOrZero
    @Column(nullable = false)
    @Builder.Default
    private Double price = 0.0;

    // References userId in auth-service (no FK across services)
    @NotNull
    @Column(nullable = false)
    private Integer instructorId;

    private String instructorName;

    private String thumbnailUrl;

    // Total duration in minutes — updated when lessons are added
    @Builder.Default
    private Integer totalDuration = 0;

    @Column(nullable = false)
    @Builder.Default
    private Boolean isPublished = false;

    @Column(nullable = false)
    @Builder.Default
    private String language = "English";

    // PENDING (waiting admin approval) / APPROVED / REJECTED
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private ApprovalStatus approvalStatus = ApprovalStatus.DRAFT;

    // Average rating — updated when reviews are submitted
    @Builder.Default
    private Double rating = 0.0;

    @Builder.Default
    private Integer totalEnrollments = 0;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    // ── Enums ──────────────────────────────────────────────────────────────

    public enum Level {
        BEGINNER, INTERMEDIATE, ADVANCED
    }

    public enum ApprovalStatus {
        DRAFT, PENDING, APPROVED, REJECTED
    }
}