package com.edulearn.progress.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;

@Data
@Builder
public class CertificateResponse {

    private Integer certificateId;
    private Integer studentId;
    private Integer courseId;
    private LocalDate issuedAt;
    private String certificateUrl;
    private String verificationCode;
    private String instructorName;
    private String courseName;
    private String message;
}