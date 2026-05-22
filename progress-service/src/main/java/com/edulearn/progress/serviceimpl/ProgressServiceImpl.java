package com.edulearn.progress.serviceimpl;

import com.edulearn.progress.dto.CertificateResponse;
import com.edulearn.progress.dto.ProgressResponse;
import com.edulearn.progress.dto.TrackProgressRequest;
import com.edulearn.progress.entity.Certificate;
import com.edulearn.progress.entity.Progress;
import com.edulearn.progress.mapper.CertificateMapper;
import com.edulearn.progress.mapper.ProgressMapper;
import com.edulearn.progress.repository.CertificateRepository;
import com.edulearn.progress.repository.ProgressRepository;
import com.edulearn.progress.service.ProgressService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProgressServiceImpl implements ProgressService {

    private final ProgressRepository    progressRepository;
    private final CertificateRepository certificateRepository;
    private final ProgressMapper        progressMapper;
    private final CertificateMapper     certificateMapper;
    private final com.edulearn.progress.producer.NotificationProducer notificationProducer;

    // ─── TRACK PROGRESS ──────────────────────────────────────
    // Updates watched seconds for a lesson.
    // If lesson already exists, updates it. Otherwise creates new.
    @Override
    @Transactional
    public ProgressResponse trackProgress(TrackProgressRequest request) {

        Progress progress = progressRepository
                .findByStudentIdAndLessonId(
                        request.getStudentId(),
                        request.getLessonId())
                .orElse(progressMapper.toEntity(request));

        // Update watched seconds
        progress.setWatchedSeconds(request.getWatchedSeconds());

        Progress saved = progressRepository.save(progress);
        log.info("Progress tracked for student {} lesson {}",
                request.getStudentId(), request.getLessonId());
        return progressMapper.toResponse(saved);
    }

    // ─── MARK LESSON COMPLETE ────────────────────────────────
    @Override
    @Transactional
    public ProgressResponse markLessonComplete(
            Integer studentId, Integer courseId, Integer lessonId) {

        Progress progress = progressRepository
                .findByStudentIdAndLessonId(studentId, lessonId)
                .orElse(Progress.builder()
                        .studentId(studentId)
                        .courseId(courseId)
                        .lessonId(lessonId)
                        .watchedSeconds(0)
                        .build());

        progress.setIsCompleted(true);
        progress.setCompletedAt(LocalDateTime.now());
        Progress saved = progressRepository.save(progress);

        log.info("Lesson {} marked complete for student {}",
                lessonId, studentId);
        return progressMapper.toResponse(saved);
    }

    // ─── GET COURSE PROGRESS ─────────────────────────────────
    // Returns completion percentage (0-100).
    // Note: totalLessons must be passed by the caller or fetched
    // from lesson-service. Here we use completed count directly.
    @Override
    public Integer getCourseProgress(
            Integer studentId, Integer courseId) {

        List<Progress> allProgress = progressRepository
                .findByStudentIdAndCourseId(studentId, courseId);

        if (allProgress.isEmpty()) return 0;

        long completedCount = allProgress.stream()
                .filter(Progress::getIsCompleted)
                .count();

        int totalLessons = allProgress.size();
        int percentage   = (int) ((completedCount * 100) / totalLessons);

        log.info("Course progress for student {} course {}: {}%",
                studentId, courseId, percentage);
        return percentage;
    }

    // ─── GET LESSON PROGRESS ─────────────────────────────────
    @Override
    public ProgressResponse getLessonProgress(
            Integer studentId, Integer lessonId) {

        Progress progress = progressRepository
                .findByStudentIdAndLessonId(studentId, lessonId)
                .orElseThrow(() -> new RuntimeException(
                        "No progress found for student "
                        + studentId + " lesson " + lessonId));
        return progressMapper.toResponse(progress);
    }

    // ─── GET ALL PROGRESS BY STUDENT ─────────────────────────
    @Override
    public List<ProgressResponse> getAllProgressByStudent(
            Integer studentId) {

        return progressRepository.findByStudentId(studentId)
                .stream()
                .map(progressMapper::toResponse)
                .collect(Collectors.toList());
    }

    // ─── ISSUE CERTIFICATE ───────────────────────────────────
    // Can only issue if course is 100% complete.
    // Each student-course pair gets only one certificate.
    @Override
    @Transactional
    public CertificateResponse issueCertificate(
            Integer studentId, Integer courseId,
            String courseName, String instructorName) {

        // Check if already issued
        if (certificateRepository.existsByStudentIdAndCourseId(
                studentId, courseId)) {
            Certificate existing = certificateRepository
                    .findByStudentIdAndCourseId(studentId, courseId)
                    .orElseThrow(() -> new RuntimeException(
                            "Certificate not found"));
            return certificateMapper.toResponse(
                    existing, "Certificate already issued");
        }

        // Check course is 100% complete
        Integer progress = getCourseProgress(studentId, courseId);
        if (progress < 100) {
            throw new RuntimeException(
                    "Cannot issue certificate. Course completion is "
                    + progress + "%. Need 100%.");
        }

        // Generate unique verification code (UUID)
        String verificationCode = UUID.randomUUID().toString();

        Certificate certificate = Certificate.builder()
                .studentId(studentId)
                .courseId(courseId)
                .courseName(courseName)
                .instructorName(instructorName)
                .verificationCode(verificationCode)
                .certificateUrl("/certificates/download/"
                        + verificationCode)
                .build();

        Certificate saved = certificateRepository.save(certificate);
        log.info("Certificate issued for student {} course {} | code: {}",
                studentId, courseId, verificationCode);

        // Send Notification
        try {
            notificationProducer.sendNotification(com.edulearn.progress.dto.SendNotificationRequest.builder()
                    .userId(studentId)
                    .type("CERTIFICATION")
                    .title("Certificate Earned!")
                    .message("Congratulations! You've earned a certificate for: " + courseName)
                    .relatedEntityId(courseId)
                    .relatedEntityType("COURSE")
                    .build());
        } catch (Exception e) {
            log.error("Failed to send certificate notification: {}", e.getMessage());
        }

        return certificateMapper.toResponse(saved,
                "Certificate issued successfully!");
    }

    // ─── GET CERTIFICATE ─────────────────────────────────────
    @Override
    public CertificateResponse getCertificate(
            Integer studentId, Integer courseId) {

        Certificate certificate = certificateRepository
                .findByStudentIdAndCourseId(studentId, courseId)
                .orElseThrow(() -> new RuntimeException(
                        "Certificate not found for student "
                        + studentId + " course " + courseId));

        return certificateMapper.toResponse(certificate, null);
    }

    // ─── VERIFY CERTIFICATE ──────────────────────────────────
    // Public endpoint — no login required (spec section 2.4)
    @Override
    public CertificateResponse verifyCertificate(
            String verificationCode) {

        Certificate certificate = certificateRepository
                .findByVerificationCode(verificationCode)
                .orElseThrow(() -> new RuntimeException(
                        "Invalid verification code: "
                        + verificationCode));

        log.info("Certificate verified: {}", verificationCode);
        return certificateMapper.toResponse(certificate,
                "Certificate is valid and authentic.");
    }
}