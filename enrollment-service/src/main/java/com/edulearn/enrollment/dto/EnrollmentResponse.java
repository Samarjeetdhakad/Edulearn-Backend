package com.edulearn.enrollment.dto;

import com.edulearn.enrollment.entity.Enrollment;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;

@Data
@Builder
public class EnrollmentResponse {

    private Integer enrollmentId;
    private Integer studentId;
    private Integer courseId;
    private LocalDate enrolledAt;
    private LocalDate completedAt;
    private Enrollment.EnrollmentStatus status;
    private Integer progressPercent;
    private Boolean certificateIssued;
}