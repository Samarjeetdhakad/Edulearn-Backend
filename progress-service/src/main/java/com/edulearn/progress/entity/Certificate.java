package com.edulearn.progress.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDate;

@Entity
@Table(name = "certificates")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Certificate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer certificateId;

    // References userId from auth-service
    @Column(nullable = false)
    private Integer studentId;

    // References courseId from course-service
    @Column(nullable = false)
    private Integer courseId;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDate issuedAt;

    // URL to the generated certificate PDF
    private String certificateUrl;

    // Unique UUID for third-party verification (spec section 6)
    @Column(nullable = false, unique = true)
    private String verificationCode;

    private String instructorName;

    private String courseName;
}