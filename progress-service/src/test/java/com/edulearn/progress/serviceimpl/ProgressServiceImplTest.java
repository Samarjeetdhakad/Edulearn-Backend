package com.edulearn.progress.serviceimpl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.edulearn.progress.dto.CertificateResponse;
import com.edulearn.progress.dto.ProgressResponse;
import com.edulearn.progress.dto.SendNotificationRequest;
import com.edulearn.progress.dto.TrackProgressRequest;
import com.edulearn.progress.entity.Certificate;
import com.edulearn.progress.entity.Progress;
import com.edulearn.progress.mapper.CertificateMapper;
import com.edulearn.progress.mapper.ProgressMapper;
import com.edulearn.progress.producer.NotificationProducer;
import com.edulearn.progress.repository.CertificateRepository;
import com.edulearn.progress.repository.ProgressRepository;

@ExtendWith(MockitoExtension.class)
class ProgressServiceImplTest {

    @Mock
    private ProgressRepository progressRepository;

    @Mock
    private CertificateRepository certificateRepository;

    @Mock
    private ProgressMapper progressMapper;

    @Mock
    private CertificateMapper certificateMapper;

    @Mock
    private NotificationProducer notificationProducer;

    @InjectMocks
    private ProgressServiceImpl progressService;

    @Test
    void trackProgressUpdatesExistingRecord() {
        TrackProgressRequest request = trackRequest();
        Progress existing = baseProgress();
        ProgressResponse response = ProgressResponse.builder().progressId(1).watchedSeconds(320).build();
        when(progressRepository.findByStudentIdAndLessonId(4, 11)).thenReturn(Optional.of(existing));
        when(progressRepository.save(existing)).thenReturn(existing);
        when(progressMapper.toResponse(existing)).thenReturn(response);

        ProgressResponse result = progressService.trackProgress(request);

        assertThat(existing.getWatchedSeconds()).isEqualTo(320);
        assertThat(result.getWatchedSeconds()).isEqualTo(320);
    }

    @Test
    void trackProgressCreatesNewRecordWhenMissing() {
        TrackProgressRequest request = trackRequest();
        Progress mapped = baseProgress();
        ProgressResponse response = ProgressResponse.builder().progressId(1).watchedSeconds(320).build();
        when(progressRepository.findByStudentIdAndLessonId(4, 11)).thenReturn(Optional.empty());
        when(progressMapper.toEntity(request)).thenReturn(mapped);
        when(progressRepository.save(mapped)).thenReturn(mapped);
        when(progressMapper.toResponse(mapped)).thenReturn(response);

        ProgressResponse result = progressService.trackProgress(request);

        verify(progressMapper).toEntity(request);
        assertThat(result.getProgressId()).isEqualTo(1);
    }

    @Test
    void markLessonCompleteCreatesOrUpdatesCompletedRecord() {
        when(progressRepository.findByStudentIdAndLessonId(4, 11)).thenReturn(Optional.of(baseProgress()));
        when(progressRepository.save(any(Progress.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(progressMapper.toResponse(any(Progress.class))).thenAnswer(invocation -> {
            Progress progress = invocation.getArgument(0);
            return ProgressResponse.builder()
                .studentId(progress.getStudentId())
                .lessonId(progress.getLessonId())
                .isCompleted(progress.getIsCompleted())
                .completedAt(progress.getCompletedAt())
                .build();
        });

        ProgressResponse response = progressService.markLessonComplete(4, 7, 11);

        assertThat(response.getIsCompleted()).isTrue();
        assertThat(response.getCompletedAt()).isNotNull();
    }

    @Test
    void getCourseProgressReturnsZeroForNoRecordsAndPercentageOtherwise() {
        when(progressRepository.findByStudentIdAndCourseId(4, 7)).thenReturn(List.of());

        assertThat(progressService.getCourseProgress(4, 7)).isZero();

        Progress complete = baseProgress();
        complete.setIsCompleted(true);
        Progress incomplete = baseProgress();
        incomplete.setProgressId(2);
        incomplete.setLessonId(12);
        incomplete.setIsCompleted(false);
        when(progressRepository.findByStudentIdAndCourseId(4, 7)).thenReturn(List.of(complete, incomplete));

        assertThat(progressService.getCourseProgress(4, 7)).isEqualTo(50);
    }

    @Test
    void getLessonProgressThrowsWhenMissing() {
        when(progressRepository.findByStudentIdAndLessonId(4, 11)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class, () -> progressService.getLessonProgress(4, 11));

        assertThat(exception.getMessage()).contains("No progress found");
    }

    @Test
    void getAllProgressByStudentMapsRecords() {
        Progress progress = baseProgress();
        ProgressResponse response = ProgressResponse.builder().progressId(1).build();
        when(progressRepository.findByStudentId(4)).thenReturn(List.of(progress));
        when(progressMapper.toResponse(progress)).thenReturn(response);

        assertThat(progressService.getAllProgressByStudent(4)).containsExactly(response);
    }

    @Test
    void issueCertificateReturnsExistingCertificateWhenAlreadyIssued() {
        Certificate certificate = baseCertificate();
        CertificateResponse response = CertificateResponse.builder().certificateId(5).message("Certificate already issued").build();
        when(certificateRepository.existsByStudentIdAndCourseId(4, 7)).thenReturn(true);
        when(certificateRepository.findByStudentIdAndCourseId(4, 7)).thenReturn(Optional.of(certificate));
        when(certificateMapper.toResponse(certificate, "Certificate already issued")).thenReturn(response);

        CertificateResponse result = progressService.issueCertificate(4, 7, "Course", "Teacher");

        assertThat(result.getMessage()).isEqualTo("Certificate already issued");
    }

    @Test
    void issueCertificateRejectsIncompleteCourse() {
        when(certificateRepository.existsByStudentIdAndCourseId(4, 7)).thenReturn(false);
        when(progressRepository.findByStudentIdAndCourseId(4, 7)).thenReturn(List.of(baseProgress()));

        RuntimeException exception = assertThrows(RuntimeException.class,
            () -> progressService.issueCertificate(4, 7, "Course", "Teacher"));

        assertThat(exception.getMessage()).contains("Need 100%");
    }

    @Test
    void issueCertificate_shouldThrowWhenNoProgressFound() {
        when(certificateRepository.existsByStudentIdAndCourseId(4, 7)).thenReturn(false);
        when(progressRepository.findByStudentIdAndCourseId(4, 7)).thenReturn(List.of());
        assertThrows(RuntimeException.class, () -> progressService.issueCertificate(4, 7, "Course", "Teacher"));
    }

    @Test
    void issueCertificateSavesAndSendsNotification() {
        Progress complete = baseProgress();
        complete.setIsCompleted(true);
        CertificateResponse response = CertificateResponse.builder().certificateId(5).message("Certificate issued successfully!").build();
        when(certificateRepository.existsByStudentIdAndCourseId(4, 7)).thenReturn(false);
        when(progressRepository.findByStudentIdAndCourseId(4, 7)).thenReturn(List.of(complete));
        when(certificateRepository.save(any(Certificate.class))).thenAnswer(invocation -> {
            Certificate certificate = invocation.getArgument(0);
            certificate.setCertificateId(5);
            return certificate;
        });
        when(certificateMapper.toResponse(any(Certificate.class), any(String.class))).thenReturn(response);

        CertificateResponse result = progressService.issueCertificate(4, 7, "Java Basics", "Mentor");

        assertThat(result.getCertificateId()).isEqualTo(5);
        ArgumentCaptor<SendNotificationRequest> notificationCaptor = ArgumentCaptor.forClass(SendNotificationRequest.class);
        verify(notificationProducer).sendNotification(notificationCaptor.capture());
        assertThat(notificationCaptor.getValue().getType()).isEqualTo("CERTIFICATION");
        assertThat(notificationCaptor.getValue().getUserId()).isEqualTo(4);
    }

    @Test
    void issueCertificateToleratesNotificationFailure() {
        Progress complete = baseProgress();
        complete.setIsCompleted(true);
        when(certificateRepository.existsByStudentIdAndCourseId(4, 7)).thenReturn(false);
        when(progressRepository.findByStudentIdAndCourseId(4, 7)).thenReturn(List.of(complete));
        when(certificateRepository.save(any(Certificate.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(certificateMapper.toResponse(any(Certificate.class), any(String.class)))
            .thenReturn(CertificateResponse.builder().message("Certificate issued successfully!").build());
        doThrow(new RuntimeException("rabbit down")).when(notificationProducer).sendNotification(any(SendNotificationRequest.class));

        assertDoesNotThrow(() -> progressService.issueCertificate(4, 7, "Java Basics", "Mentor"));
    }

    @Test
    void getCertificateAndVerifyCertificateThrowWhenMissing() {
        when(certificateRepository.findByStudentIdAndCourseId(4, 7)).thenReturn(Optional.empty());
        when(certificateRepository.findByVerificationCode("bad-code")).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> progressService.getCertificate(4, 7));
        assertThrows(RuntimeException.class, () -> progressService.verifyCertificate("bad-code"));
    }

    @Test
    void verifyCertificateReturnsMappedCertificate() {
        Certificate certificate = baseCertificate();
        CertificateResponse response = CertificateResponse.builder().certificateId(5).message("Certificate is valid and authentic.").build();
        when(certificateRepository.findByVerificationCode("code-1")).thenReturn(Optional.of(certificate));
        when(certificateMapper.toResponse(certificate, "Certificate is valid and authentic.")).thenReturn(response);

        CertificateResponse result = progressService.verifyCertificate("code-1");

        assertThat(result.getMessage()).isEqualTo("Certificate is valid and authentic.");
    }

    @Test
    void getCertificate_shouldReturnCertificateWhenFound() {
        Certificate certificate = baseCertificate();
        when(certificateRepository.findByStudentIdAndCourseId(4, 7)).thenReturn(Optional.of(certificate));
        when(certificateMapper.toResponse(certificate, null)).thenReturn(CertificateResponse.builder().certificateId(5).build());

        CertificateResponse result = progressService.getCertificate(4, 7);

        assertThat(result.getCertificateId()).isEqualTo(5);
    }

    @Test
    void issueCertificate_shouldThrowIfCertificateDisappearsAfterExistenceCheck() {
        when(certificateRepository.existsByStudentIdAndCourseId(4, 7)).thenReturn(true);
        when(certificateRepository.findByStudentIdAndCourseId(4, 7)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> progressService.issueCertificate(4, 7, "Course", "Teacher"));
    }

    private TrackProgressRequest trackRequest() {
        TrackProgressRequest request = new TrackProgressRequest();
        request.setStudentId(4);
        request.setCourseId(7);
        request.setLessonId(11);
        request.setWatchedSeconds(320);
        return request;
    }

    private Progress baseProgress() {
        return Progress.builder()
            .progressId(1)
            .studentId(4)
            .courseId(7)
            .lessonId(11)
            .watchedSeconds(120)
            .isCompleted(false)
            .lastAccessedAt(LocalDateTime.now())
            .build();
    }

    private Certificate baseCertificate() {
        return Certificate.builder()
            .certificateId(5)
            .studentId(4)
            .courseId(7)
            .issuedAt(LocalDate.now())
            .certificateUrl("/certificates/download/code-1")
            .verificationCode("code-1")
            .courseName("Java Basics")
            .instructorName("Mentor")
            .build();
    }
}
