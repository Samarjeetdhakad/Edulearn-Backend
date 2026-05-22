package com.edulearn.enrollment.serviceimpl;

import com.edulearn.enrollment.dto.EnrollRequest;
import com.edulearn.enrollment.dto.EnrollmentResponse;
import com.edulearn.enrollment.dto.UpdateProgressRequest;
import com.edulearn.enrollment.entity.Enrollment;
import com.edulearn.enrollment.mapper.EnrollmentMapper;
import com.edulearn.enrollment.repository.EnrollmentRepository;
import com.edulearn.enrollment.service.EnrollmentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class EnrollmentServiceImpl implements EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;
    private final EnrollmentMapper enrollmentMapper;
    private final com.edulearn.enrollment.producer.NotificationProducer notificationProducer;

    // ─── ENROLL ──────────────────────────────────────────────
    @Override
    @Transactional
    public EnrollmentResponse enroll(EnrollRequest request) {
        log.info("Processing enrollment request for Student: {} | Course: {}", request.getStudentId(), request.getCourseId());
        
        Enrollment enrollment = enrollmentRepository.findByStudentIdAndCourseId(request.getStudentId(), request.getCourseId())
                .orElseGet(() -> {
                    log.info("Creating NEW enrollment record...");
                    Enrollment newEnrollment = enrollmentMapper.toEntity(request);
                    return enrollmentRepository.save(newEnrollment);
                });

        // ALWAYS send/trigger notification on enrollment attempt to ensure the user gets their email
        try {
            log.info("Triggering enrollment notification for student: {}", request.getStudentId());
            com.edulearn.enrollment.dto.SendNotificationRequest notifRequest = 
                com.edulearn.enrollment.dto.SendNotificationRequest.builder()
                    .userId(request.getStudentId())
                    .type("ENROLLMENT")
                    .title("Successfully Enrolled")
                    .message("Welcome to the course! You can now start learning.")
                    .relatedEntityId(request.getCourseId())
                    .relatedEntityType("COURSE")
                    .build();
            notificationProducer.sendNotification(notifRequest);
            log.info("Enrollment notification sent to RabbitMQ successfully.");
        } catch (Exception e) {
            log.error("Failed to produce enrollment notification: {}", e.getMessage());
        }

        return enrollmentMapper.toResponse(enrollment);
    }

    // ─── UNENROLL ────────────────────────────────────────────
    @Override
    public void unenroll(Integer enrollmentId) {
        Enrollment enrollment = enrollmentRepository.findById(enrollmentId)
                .orElseThrow(() -> new RuntimeException(
                        "Enrollment not found: " + enrollmentId));
        enrollmentRepository.delete(enrollment);
        log.info("Enrollment deleted (unregistered): {}", enrollmentId);
    }

    @Override
    public void unenroll(Integer studentId, Integer courseId) {
        Enrollment enrollment = enrollmentRepository.findByStudentIdAndCourseId(studentId, courseId)
                .orElseThrow(() -> new RuntimeException(
                        "Enrollment not found for student " + studentId + " in course " + courseId));
        enrollmentRepository.delete(enrollment);
        log.info("Student {} removed from course {}", studentId, courseId);
    }

    // ─── GET BY STUDENT ──────────────────────────────────────
    @Override
    public List<EnrollmentResponse> getEnrollmentsByStudent(Integer studentId) {
        return enrollmentRepository.findByStudentId(studentId)
                .stream()
                .map(enrollmentMapper::toResponse)
                .collect(Collectors.toList());
    }

    // ─── GET BY COURSE ───────────────────────────────────────
    @Override
    public List<EnrollmentResponse> getEnrollmentsByCourse(Integer courseId) {
        return enrollmentRepository.findByCourseId(courseId)
                .stream()
                .map(enrollmentMapper::toResponse)
                .collect(Collectors.toList());
    }

    // ─── GET ALL ENROLLMENTS ─────────────────────────────────
    @Override
    public List<EnrollmentResponse> getAllEnrollments() {
        return enrollmentRepository.findAll()
                .stream()
                .map(enrollmentMapper::toResponse)
                .collect(Collectors.toList());
    }

    // ─── UPDATE PROGRESS ─────────────────────────────────────
    @Override
    public EnrollmentResponse updateProgress(UpdateProgressRequest request) {
        Enrollment enrollment = enrollmentRepository
                .findByStudentIdAndCourseId(
                        request.getStudentId(), request.getCourseId())
                .orElseThrow(() -> new RuntimeException("Enrollment not found"));

        enrollment.setProgressPercent(request.getProgressPercent());

        if (request.getProgressPercent() == 100) {
            enrollment.setStatus(Enrollment.EnrollmentStatus.COMPLETED);
            enrollment.setCompletedAt(LocalDate.now());
        }

        Enrollment updated = enrollmentRepository.save(enrollment);
        log.info("Progress updated to {}% for student {} in course {}",
                request.getProgressPercent(),
                request.getStudentId(),
                request.getCourseId());
        return enrollmentMapper.toResponse(updated);
    }

    // ─── MARK COMPLETE ───────────────────────────────────────
    @Override
    public EnrollmentResponse markComplete(Integer studentId, Integer courseId) {
        Enrollment enrollment = enrollmentRepository
                .findByStudentIdAndCourseId(studentId, courseId)
                .orElseThrow(() -> new RuntimeException("Enrollment not found"));
        enrollment.setStatus(Enrollment.EnrollmentStatus.COMPLETED);
        enrollment.setProgressPercent(100);
        enrollment.setCompletedAt(LocalDate.now());
        Enrollment updated = enrollmentRepository.save(enrollment);
        log.info("Enrollment marked complete for student {} in course {}",
                studentId, courseId);
        return enrollmentMapper.toResponse(updated);
    }

    // ─── IS ENROLLED ─────────────────────────────────────────
    @Override
    public boolean isEnrolled(Integer studentId, Integer courseId) {
        return enrollmentRepository.existsByStudentIdAndCourseId(studentId, courseId);
    }

    @Override
    public EnrollmentResponse issueCertificate(Integer studentId, Integer courseId) {
        Enrollment enrollment = enrollmentRepository
                .findByStudentIdAndCourseId(studentId, courseId)
                .orElseThrow(() -> new RuntimeException("Enrollment not found"));

        if (enrollment.getCertificateIssued()) {
            log.info("Certificate already issued for student {} in course {}", studentId, courseId);
            return enrollmentMapper.toResponse(enrollment);
        }

        if (enrollment.getProgressPercent() < 100) {
            throw new RuntimeException(
                    "Cannot issue certificate. Course not completed yet.");
        }

        enrollment.setCertificateIssued(true);
        Enrollment updated = enrollmentRepository.save(enrollment);
        log.info("Certificate issued for student {} in course {}",
                studentId, courseId);
        return enrollmentMapper.toResponse(updated);
    }

    // ─── GET ENROLLMENT COUNT ────────────────────────────────
    @Override
    public int getEnrollmentCount(Integer courseId) {
        return enrollmentRepository.countByCourseId(courseId);
    }
}