package com.edulearn.progress.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import com.edulearn.progress.entity.Certificate;

class CertificateMapperTest {

    private final CertificateMapper mapper = new CertificateMapper();

    @Test
    void toResponseCopiesCertificateFieldsAndMessage() {
        Certificate certificate = Certificate.builder()
            .certificateId(5)
            .studentId(4)
            .courseId(7)
            .issuedAt(LocalDate.now())
            .certificateUrl("/certificates/download/code-1")
            .verificationCode("code-1")
            .instructorName("Teacher")
            .courseName("Course")
            .build();

        var response = mapper.toResponse(certificate, "Issued");

        assertThat(response.getCertificateId()).isEqualTo(5);
        assertThat(response.getVerificationCode()).isEqualTo("code-1");
        assertThat(response.getMessage()).isEqualTo("Issued");
    }
}
