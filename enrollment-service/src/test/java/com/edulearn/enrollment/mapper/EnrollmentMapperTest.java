package com.edulearn.enrollment.mapper;

import com.edulearn.enrollment.dto.EnrollRequest;
import com.edulearn.enrollment.dto.EnrollmentResponse;
import com.edulearn.enrollment.entity.Enrollment;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class EnrollmentMapperTest {

    private EnrollmentMapper enrollmentMapper;

    @BeforeEach
    void setUp() {
        enrollmentMapper = new EnrollmentMapper();
    }

    @Test
    void toEntityShouldMapRequestAndApplyDefaults() {
        EnrollRequest request = new EnrollRequest();
        request.setStudentId(1001);
        request.setCourseId(2001);

        Enrollment enrollment = enrollmentMapper.toEntity(request);

        assertThat(enrollment.getStudentId()).isEqualTo(1001);
        assertThat(enrollment.getCourseId()).isEqualTo(2001);
        assertThat(enrollment.getStatus()).isEqualTo(Enrollment.EnrollmentStatus.ACTIVE);
        assertThat(enrollment.getProgressPercent()).isEqualTo(0);
        assertThat(enrollment.getCertificateIssued()).isFalse();
    }

    @Test
    void toResponseShouldMapEntityFields() {
        Enrollment enrollment = Enrollment.builder()
                .enrollmentId(1)
                .studentId(1001)
                .courseId(2001)
                .enrolledAt(LocalDate.of(2026, 5, 11))
                .completedAt(LocalDate.of(2026, 5, 20))
                .status(Enrollment.EnrollmentStatus.COMPLETED)
                .progressPercent(100)
                .certificateIssued(true)
                .build();

        EnrollmentResponse response = enrollmentMapper.toResponse(enrollment);

        assertThat(response.getEnrollmentId()).isEqualTo(1);
        assertThat(response.getStudentId()).isEqualTo(1001);
        assertThat(response.getCourseId()).isEqualTo(2001);
        assertThat(response.getStatus()).isEqualTo(Enrollment.EnrollmentStatus.COMPLETED);
        assertThat(response.getProgressPercent()).isEqualTo(100);
        assertThat(response.getCertificateIssued()).isTrue();
    }
}
