package com.edulearn.enrollment.serviceimpl;

import com.edulearn.enrollment.dto.EnrollRequest;
import com.edulearn.enrollment.dto.EnrollmentResponse;
import com.edulearn.enrollment.dto.SendNotificationRequest;
import com.edulearn.enrollment.dto.UpdateProgressRequest;
import com.edulearn.enrollment.entity.Enrollment;
import com.edulearn.enrollment.mapper.EnrollmentMapper;
import com.edulearn.enrollment.producer.NotificationProducer;
import com.edulearn.enrollment.repository.EnrollmentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EnrollmentServiceImplTest {

    @Mock
    private EnrollmentRepository enrollmentRepository;

    @Mock
    private NotificationProducer notificationProducer;

    private EnrollmentServiceImpl enrollmentService;

    @BeforeEach
    void setUp() {
        enrollmentService = new EnrollmentServiceImpl(
                enrollmentRepository,
                new EnrollmentMapper(),
                notificationProducer
        );
    }

    @Test
    void enrollShouldCreateNewEnrollmentWhenAbsentAndSendNotification() {
        EnrollRequest request = enrollRequest(1001, 2001);
        Enrollment savedEnrollment = baseEnrollment();

        when(enrollmentRepository.findByStudentIdAndCourseId(1001, 2001))
                .thenReturn(Optional.empty());
        when(enrollmentRepository.save(any(Enrollment.class))).thenReturn(savedEnrollment);

        EnrollmentResponse response = enrollmentService.enroll(request);

        ArgumentCaptor<Enrollment> enrollmentCaptor = ArgumentCaptor.forClass(Enrollment.class);
        verify(enrollmentRepository).save(enrollmentCaptor.capture());
        Enrollment persisted = enrollmentCaptor.getValue();

        assertThat(persisted.getStudentId()).isEqualTo(1001);
        assertThat(persisted.getCourseId()).isEqualTo(2001);
        assertThat(persisted.getStatus()).isEqualTo(Enrollment.EnrollmentStatus.ACTIVE);
        assertThat(response.getEnrollmentId()).isEqualTo(savedEnrollment.getEnrollmentId());
        verify(notificationProducer).sendNotification(any(SendNotificationRequest.class));
    }

    @Test
    void enrollShouldReuseExistingEnrollmentAndStillSendNotification() {
        Enrollment existing = baseEnrollment();
        EnrollRequest request = enrollRequest(1001, 2001);

        when(enrollmentRepository.findByStudentIdAndCourseId(1001, 2001))
                .thenReturn(Optional.of(existing));

        EnrollmentResponse response = enrollmentService.enroll(request);

        verify(enrollmentRepository, never()).save(any(Enrollment.class));
        verify(notificationProducer).sendNotification(any(SendNotificationRequest.class));
        assertThat(response.getEnrollmentId()).isEqualTo(existing.getEnrollmentId());
    }

    @Test
    void enrollShouldStillReturnResponseWhenNotificationFails() {
        Enrollment existing = baseEnrollment();
        EnrollRequest request = enrollRequest(1001, 2001);

        when(enrollmentRepository.findByStudentIdAndCourseId(1001, 2001))
                .thenReturn(Optional.of(existing));
        doThrow(new RuntimeException("RabbitMQ unavailable"))
                .when(notificationProducer).sendNotification(any(SendNotificationRequest.class));

        EnrollmentResponse response = enrollmentService.enroll(request);

        assertThat(response.getEnrollmentId()).isEqualTo(existing.getEnrollmentId());
    }

    @Test
    void unenrollByEnrollmentIdShouldDeleteExistingEnrollment() {
        Enrollment enrollment = baseEnrollment();
        when(enrollmentRepository.findById(1)).thenReturn(Optional.of(enrollment));

        enrollmentService.unenroll(1);

        verify(enrollmentRepository).delete(enrollment);
    }

    @Test
    void unenrollByEnrollmentIdShouldThrowWhenMissing() {
        when(enrollmentRepository.findById(99)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> enrollmentService.unenroll(99)
        );

        assertThat(exception.getMessage()).isEqualTo("Enrollment not found: 99");
    }

    @Test
    void unenrollByStudentAndCourseShouldDeleteExistingEnrollment() {
        Enrollment enrollment = baseEnrollment();
        when(enrollmentRepository.findByStudentIdAndCourseId(1001, 2001))
                .thenReturn(Optional.of(enrollment));

        enrollmentService.unenroll(1001, 2001);

        verify(enrollmentRepository).delete(enrollment);
    }

    @Test
    void unenrollByStudentAndCourseShouldThrowWhenMissing() {
        when(enrollmentRepository.findByStudentIdAndCourseId(1001, 2001))
                .thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> enrollmentService.unenroll(1001, 2001)
        );

        assertThat(exception.getMessage())
                .isEqualTo("Enrollment not found for student 1001 in course 2001");
    }

    @Test
    void getEnrollmentsByStudentShouldReturnMappedResults() {
        when(enrollmentRepository.findByStudentId(1001)).thenReturn(List.of(baseEnrollment()));

        List<EnrollmentResponse> responses = enrollmentService.getEnrollmentsByStudent(1001);

        assertThat(responses).hasSize(1);
        assertThat(responses.get(0).getStudentId()).isEqualTo(1001);
    }

    @Test
    void getEnrollmentsByCourseShouldReturnMappedResults() {
        when(enrollmentRepository.findByCourseId(2001)).thenReturn(List.of(baseEnrollment()));

        List<EnrollmentResponse> responses = enrollmentService.getEnrollmentsByCourse(2001);

        assertThat(responses).hasSize(1);
        assertThat(responses.get(0).getCourseId()).isEqualTo(2001);
    }

    @Test
    void getAllEnrollmentsShouldReturnMappedResults() {
        when(enrollmentRepository.findAll()).thenReturn(List.of(baseEnrollment()));

        List<EnrollmentResponse> responses = enrollmentService.getAllEnrollments();

        assertThat(responses).hasSize(1);
        assertThat(responses.get(0).getEnrollmentId()).isEqualTo(1);
    }

    @Test
    void updateProgressShouldUpdateProgressOnlyWhenBelowHundred() {
        Enrollment enrollment = baseEnrollment();
        UpdateProgressRequest request = updateRequest(1001, 2001, 75);

        when(enrollmentRepository.findByStudentIdAndCourseId(1001, 2001))
                .thenReturn(Optional.of(enrollment));
        when(enrollmentRepository.save(enrollment)).thenReturn(enrollment);

        EnrollmentResponse response = enrollmentService.updateProgress(request);

        assertThat(enrollment.getProgressPercent()).isEqualTo(75);
        assertThat(enrollment.getStatus()).isEqualTo(Enrollment.EnrollmentStatus.ACTIVE);
        assertThat(enrollment.getCompletedAt()).isNull();
        assertThat(response.getProgressPercent()).isEqualTo(75);
    }

    @Test
    void updateProgressShouldCompleteEnrollmentAtHundredPercent() {
        Enrollment enrollment = baseEnrollment();
        UpdateProgressRequest request = updateRequest(1001, 2001, 100);

        when(enrollmentRepository.findByStudentIdAndCourseId(1001, 2001))
                .thenReturn(Optional.of(enrollment));
        when(enrollmentRepository.save(enrollment)).thenReturn(enrollment);

        EnrollmentResponse response = enrollmentService.updateProgress(request);

        assertThat(enrollment.getProgressPercent()).isEqualTo(100);
        assertThat(enrollment.getStatus()).isEqualTo(Enrollment.EnrollmentStatus.COMPLETED);
        assertThat(enrollment.getCompletedAt()).isEqualTo(LocalDate.now());
        assertThat(response.getStatus()).isEqualTo(Enrollment.EnrollmentStatus.COMPLETED);
    }

    @Test
    void updateProgressShouldThrowWhenEnrollmentMissing() {
        UpdateProgressRequest request = updateRequest(1001, 2001, 10);
        when(enrollmentRepository.findByStudentIdAndCourseId(1001, 2001))
                .thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> enrollmentService.updateProgress(request)
        );

        assertThat(exception.getMessage()).isEqualTo("Enrollment not found");
    }

    @Test
    void markCompleteShouldSetCompletedState() {
        Enrollment enrollment = baseEnrollment();
        when(enrollmentRepository.findByStudentIdAndCourseId(1001, 2001))
                .thenReturn(Optional.of(enrollment));
        when(enrollmentRepository.save(enrollment)).thenReturn(enrollment);

        EnrollmentResponse response = enrollmentService.markComplete(1001, 2001);

        assertThat(enrollment.getStatus()).isEqualTo(Enrollment.EnrollmentStatus.COMPLETED);
        assertThat(enrollment.getProgressPercent()).isEqualTo(100);
        assertThat(enrollment.getCompletedAt()).isEqualTo(LocalDate.now());
        assertThat(response.getStatus()).isEqualTo(Enrollment.EnrollmentStatus.COMPLETED);
    }

    @Test
    void markComplete_shouldThrowWhenEnrollmentMissing() {
        when(enrollmentRepository.findByStudentIdAndCourseId(1001, 2001))
                .thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> enrollmentService.markComplete(1001, 2001));
    }

    @Test
    void isEnrolledShouldDelegateToRepository() {
        when(enrollmentRepository.existsByStudentIdAndCourseId(1001, 2001)).thenReturn(true);

        boolean enrolled = enrollmentService.isEnrolled(1001, 2001);

        assertThat(enrolled).isTrue();
    }

    @Test
    void isEnrolled_shouldReturnFalseWhenNotPresent() {
        when(enrollmentRepository.existsByStudentIdAndCourseId(1001, 2001)).thenReturn(false);
        boolean enrolled = enrollmentService.isEnrolled(1001, 2001);
        assertThat(enrolled).isFalse();
    }

    @Test
    void issueCertificateShouldThrowWhenEnrollmentMissing() {
        when(enrollmentRepository.findByStudentIdAndCourseId(1001, 2001))
                .thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> enrollmentService.issueCertificate(1001, 2001)
        );

        assertThat(exception.getMessage()).isEqualTo("Enrollment not found");
    }

    @Test
    void issueCertificateShouldThrowWhenCourseNotCompleted() {
        Enrollment enrollment = baseEnrollment();
        enrollment.setProgressPercent(60);
        when(enrollmentRepository.findByStudentIdAndCourseId(1001, 2001))
                .thenReturn(Optional.of(enrollment));

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> enrollmentService.issueCertificate(1001, 2001)
        );

        assertThat(exception.getMessage())
                .isEqualTo("Cannot issue certificate. Course not completed yet.");
        verify(enrollmentRepository, never()).save(any(Enrollment.class));
    }

    @Test
    void issueCertificateShouldPersistCertificateFlagWhenCompleted() {
        Enrollment enrollment = baseEnrollment();
        enrollment.setProgressPercent(100);
        enrollment.setStatus(Enrollment.EnrollmentStatus.COMPLETED);
        enrollment.setCompletedAt(LocalDate.now());
        when(enrollmentRepository.findByStudentIdAndCourseId(1001, 2001))
                .thenReturn(Optional.of(enrollment));
        when(enrollmentRepository.save(enrollment)).thenReturn(enrollment);

        EnrollmentResponse response = enrollmentService.issueCertificate(1001, 2001);

        assertThat(enrollment.getCertificateIssued()).isTrue();
        assertThat(response.getCertificateIssued()).isTrue();
    }

    @Test
    void issueCertificate_shouldStillReturnTrueWhenAlreadyIssued() {
        Enrollment enrollment = baseEnrollment();
        enrollment.setCertificateIssued(true);
        enrollment.setProgressPercent(100);
        enrollment.setStatus(Enrollment.EnrollmentStatus.COMPLETED);
        when(enrollmentRepository.findByStudentIdAndCourseId(1001, 2001))
                .thenReturn(Optional.of(enrollment));

        EnrollmentResponse response = enrollmentService.issueCertificate(1001, 2001);

        assertThat(response.getCertificateIssued()).isTrue();
        verify(enrollmentRepository, never()).save(any(Enrollment.class));
    }

    @Test
    void getEnrollmentCountShouldReturnRepositoryCount() {
        when(enrollmentRepository.countByCourseId(2001)).thenReturn(5);

        int count = enrollmentService.getEnrollmentCount(2001);

        assertThat(count).isEqualTo(5);
    }

    private Enrollment baseEnrollment() {
        return Enrollment.builder()
                .enrollmentId(1)
                .studentId(1001)
                .courseId(2001)
                .enrolledAt(LocalDate.of(2026, 5, 11))
                .status(Enrollment.EnrollmentStatus.ACTIVE)
                .progressPercent(0)
                .certificateIssued(false)
                .build();
    }

    private EnrollRequest enrollRequest(Integer studentId, Integer courseId) {
        EnrollRequest request = new EnrollRequest();
        request.setStudentId(studentId);
        request.setCourseId(courseId);
        return request;
    }

    private UpdateProgressRequest updateRequest(Integer studentId, Integer courseId, Integer progress) {
        UpdateProgressRequest request = new UpdateProgressRequest();
        request.setStudentId(studentId);
        request.setCourseId(courseId);
        request.setProgressPercent(progress);
        return request;
    }
}
