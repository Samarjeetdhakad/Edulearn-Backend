package com.edulearn.progress.mapper;

import com.edulearn.progress.dto.CertificateResponse;
import com.edulearn.progress.entity.Certificate;
import org.springframework.stereotype.Component;

@Component
public class CertificateMapper {

    // ── Certificate Entity → CertificateResponse ─────────────
    public CertificateResponse toResponse(
            Certificate certificate, String message) {
        return CertificateResponse.builder()
                .certificateId(certificate.getCertificateId())
                .studentId(certificate.getStudentId())
                .courseId(certificate.getCourseId())
                .issuedAt(certificate.getIssuedAt())
                .certificateUrl(certificate.getCertificateUrl())
                .verificationCode(certificate.getVerificationCode())
                .instructorName(certificate.getInstructorName())
                .courseName(certificate.getCourseName())
                .message(message)
                .build();
    }
}