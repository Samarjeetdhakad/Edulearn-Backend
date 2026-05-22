package com.edulearn.lesson.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "resources")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Resource {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer resourceId;

    // Many resources belong to one lesson
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "lesson_id", nullable = false)
    private Lesson lesson;

    @NotBlank
    @Column(nullable = false)
    private String name;

    @Column(columnDefinition = "LONGTEXT")
    private String fileUrl;

    // PDF, SLIDE, CODE, etc.
    private String fileType;

    private Long sizeKb;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime uploadedAt;
}