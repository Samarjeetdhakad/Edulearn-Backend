package com.edulearn.lesson.entity;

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
@Table(name = "lessons")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Lesson {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer lessonId;

    // References courseId from course-service (no FK across services)
    @NotNull
    @Column(nullable = false)
    private Integer courseId;

    @NotBlank
    @Column(nullable = false)
    private String title;

    // VIDEO, ARTICLE, PDF
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private ContentType contentType = ContentType.VIDEO;

    @Column(columnDefinition = "LONGTEXT")
    private String contentUrl;

    @Builder.Default
    private Integer durationMinutes = 0;

    // Display order within the course
    @Builder.Default
    private Integer orderIndex = 0;

    @Column(columnDefinition = "TEXT")
    private String description;

    // If true, accessible without enrollment (free preview)
    @Builder.Default
    private Boolean isPreview = false;

    // Supplementary resources attached to this lesson
    @OneToMany(mappedBy = "lesson", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Resource> resources = new ArrayList<>();

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    // ── Enums ─────────────────────────────────────────────────
    public enum ContentType {
        VIDEO, ARTICLE, PDF
    }
}