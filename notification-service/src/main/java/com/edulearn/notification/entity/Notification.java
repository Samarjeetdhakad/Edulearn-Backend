package com.edulearn.notification.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "notifications")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer notificationId;

    // References userId from auth-service
    @Column(nullable = false)
    private Integer userId;

    // e.g. ENROLLMENT, PAYMENT, QUIZ, CERTIFICATE, COURSE
    @Column(nullable = false)
    private String type;

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String message;

    @Builder.Default
    private Boolean isRead = false;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    // e.g. courseId, quizId — for deep linking in the UI
    private Integer relatedEntityId;

    // e.g. "COURSE", "QUIZ", "PAYMENT", "CERTIFICATE"
    private String relatedEntityType;
}