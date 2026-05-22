package com.edulearn.enrollment.mapper;

import com.edulearn.enrollment.dto.EnrollRequest;
import com.edulearn.enrollment.dto.EnrollmentResponse;
import com.edulearn.enrollment.entity.Enrollment;
import org.springframework.stereotype.Component;

@Component
public class EnrollmentMapper {

    // ─── EnrollRequest → Enrollment Entity ───────────────────
    public Enrollment toEntity(EnrollRequest request) {
        return Enrollment.builder()
                .studentId(request.getStudentId())
                .courseId(request.getCourseId())
                .status(Enrollment.EnrollmentStatus.ACTIVE)
                .progressPercent(0)
                .certificateIssued(false)
                .build();
    }

    // ─── Enrollment Entity → EnrollmentResponse ──────────────
    public EnrollmentResponse toResponse(Enrollment enrollment) {
        return EnrollmentResponse.builder()
                .enrollmentId(enrollment.getEnrollmentId())
                .studentId(enrollment.getStudentId())
                .courseId(enrollment.getCourseId())
                .enrolledAt(enrollment.getEnrolledAt())
                .completedAt(enrollment.getCompletedAt())
                .status(enrollment.getStatus())
                .progressPercent(enrollment.getProgressPercent())
                .certificateIssued(enrollment.getCertificateIssued())
                .build();
    }
}