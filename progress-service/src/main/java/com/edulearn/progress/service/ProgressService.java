package com.edulearn.progress.service;

import com.edulearn.progress.dto.CertificateResponse;
import com.edulearn.progress.dto.ProgressResponse;
import com.edulearn.progress.dto.TrackProgressRequest;

import java.util.List;

public interface ProgressService {

    // ── Progress ──────────────────────────────────────────────

    // Track / update watch time for a lesson
    ProgressResponse trackProgress(TrackProgressRequest request);

    // Mark a specific lesson as completed
    ProgressResponse markLessonComplete(
            Integer studentId, Integer courseId, Integer lessonId);

    // Get course-level completion percentage (0-100)
    Integer getCourseProgress(Integer studentId, Integer courseId);

    // Get progress for a specific lesson
    ProgressResponse getLessonProgress(
            Integer studentId, Integer lessonId);

    // Get all progress records for a student
    List<ProgressResponse> getAllProgressByStudent(Integer studentId);

    // ── Certificate ───────────────────────────────────────────

    // Issue certificate when course is 100% complete
    CertificateResponse issueCertificate(
            Integer studentId, Integer courseId,
            String courseName, String instructorName);

    // Get certificate for a student and course
    CertificateResponse getCertificate(
            Integer studentId, Integer courseId);

    // Verify certificate by verification code (public endpoint)
    CertificateResponse verifyCertificate(String verificationCode);
}