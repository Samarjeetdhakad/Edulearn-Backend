package com.edulearn.enrollment.service;

import com.edulearn.enrollment.dto.EnrollRequest;
import com.edulearn.enrollment.dto.EnrollmentResponse;
import com.edulearn.enrollment.dto.UpdateProgressRequest;

import java.util.List;

public interface EnrollmentService {

    EnrollmentResponse enroll(EnrollRequest request);

    void unenroll(Integer enrollmentId);
    void unenroll(Integer studentId, Integer courseId);

    List<EnrollmentResponse> getEnrollmentsByStudent(Integer studentId);

    List<EnrollmentResponse> getEnrollmentsByCourse(Integer courseId);

    List<EnrollmentResponse> getAllEnrollments();

    EnrollmentResponse updateProgress(UpdateProgressRequest request);

    EnrollmentResponse markComplete(Integer studentId, Integer courseId);

    boolean isEnrolled(Integer studentId, Integer courseId);

    EnrollmentResponse issueCertificate(Integer studentId, Integer courseId);

    int getEnrollmentCount(Integer courseId);
}