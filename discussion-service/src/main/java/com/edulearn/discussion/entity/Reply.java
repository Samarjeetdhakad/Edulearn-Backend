package com.edulearn.discussion.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "replies")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Reply {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer replyId;

    // Many replies belong to one thread
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "thread_id", nullable = false)
    private DiscussionThread thread;

    // References userId from auth-service
    @Column(nullable = false)
    private Integer authorId;

    @Builder.Default
    @Column(nullable = false)
    private String authorRole = "STUDENT";

    @Column(columnDefinition = "TEXT", nullable = false)
    private String body;

    // Marked as best answer by instructor
    @Builder.Default
    private Boolean isAccepted = false;

    // Number of upvotes from other users
    @Builder.Default
    private Integer upvotes = 0;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;
}