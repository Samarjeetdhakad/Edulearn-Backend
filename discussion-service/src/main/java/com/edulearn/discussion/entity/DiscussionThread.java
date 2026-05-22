package com.edulearn.discussion.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "discussion_threads")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DiscussionThread {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer threadId;

    // References courseId from course-service
    @Column(nullable = false)
    private Integer courseId;

    // References lessonId from lesson-service (optional)
    private Integer lessonId;

    // References userId from auth-service
    @Column(nullable = false)
    private Integer authorId;

    @Builder.Default
    @Column(nullable = false)
    private String authorRole = "STUDENT";

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String body;

    @Builder.Default
    private Boolean isPinned = false;

    @Builder.Default
    private Boolean isClosed = false;

    // Replies linked to this thread
    @OneToMany(mappedBy = "thread",
               cascade = CascadeType.ALL,
               orphanRemoval = true)
    @Builder.Default
    private List<Reply> replies = new ArrayList<>();

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;
}