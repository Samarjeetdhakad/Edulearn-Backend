package com.edulearn.enrollment.controller;

import com.edulearn.enrollment.dto.EnrollRequest;
import com.edulearn.enrollment.dto.EnrollmentResponse;
import com.edulearn.enrollment.dto.UpdateProgressRequest;
import com.edulearn.enrollment.entity.Enrollment;
import com.edulearn.enrollment.service.EnrollmentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EnrollmentResourceTest {

    @Mock
    private EnrollmentService enrollmentService;

    private EnrollmentResource enrollmentResource;

    @BeforeEach
    void setUp() {
        enrollmentResource = new EnrollmentResource(enrollmentService);
    }

    @Test
    void enrollShouldReturnCreatedResponse() {
        EnrollRequest request = new EnrollRequest();
        EnrollmentResponse response = response();
        when(enrollmentService.enroll(request)).thenReturn(response);

        ResponseEntity<EnrollmentResponse> entity = enrollmentResource.enroll(request);

        assertThat(entity.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(entity.getBody()).isEqualTo(response);
    }

    @Test
    void unenrollByIdShouldReturnSuccessMessage() {
        ResponseEntity<String> entity = enrollmentResource.unenroll(1);

        verify(enrollmentService).unenroll(1);
        assertThat(entity.getBody()).isEqualTo("Unenrolled successfully");
    }

    @Test
    void removeStudentShouldReturnSuccessMessage() {
        ResponseEntity<String> entity = enrollmentResource.removeStudent(1001, 2001);

        verify(enrollmentService).unenroll(1001, 2001);
        assertThat(entity.getBody()).isEqualTo("Student removed from course successfully");
    }

    @Test
    void getByStudentShouldReturnResponses() {
        List<EnrollmentResponse> responses = List.of(response());
        when(enrollmentService.getEnrollmentsByStudent(1001)).thenReturn(responses);

        ResponseEntity<List<EnrollmentResponse>> entity = enrollmentResource.getByStudent(1001);

        assertThat(entity.getBody()).isEqualTo(responses);
    }

    @Test
    void getByCourseShouldReturnResponses() {
        List<EnrollmentResponse> responses = List.of(response());
        when(enrollmentService.getEnrollmentsByCourse(2001)).thenReturn(responses);

        ResponseEntity<List<EnrollmentResponse>> entity = enrollmentResource.getByCourse(2001);

        assertThat(entity.getBody()).isEqualTo(responses);
    }

    @Test
    void getAllShouldReturnResponses() {
        List<EnrollmentResponse> responses = List.of(response());
        when(enrollmentService.getAllEnrollments()).thenReturn(responses);

        ResponseEntity<List<EnrollmentResponse>> entity = enrollmentResource.getAll();

        assertThat(entity.getBody()).isEqualTo(responses);
    }

    @Test
    void updateProgressShouldReturnUpdatedResponse() {
        UpdateProgressRequest request = new UpdateProgressRequest();
        EnrollmentResponse response = response();
        when(enrollmentService.updateProgress(request)).thenReturn(response);

        ResponseEntity<EnrollmentResponse> entity = enrollmentResource.updateProgress(request);

        assertThat(entity.getBody()).isEqualTo(response);
    }

    @Test
    void markCompleteShouldReturnUpdatedResponse() {
        EnrollmentResponse response = response();
        when(enrollmentService.markComplete(1001, 2001)).thenReturn(response);

        ResponseEntity<EnrollmentResponse> entity = enrollmentResource.markComplete(1001, 2001);

        assertThat(entity.getBody()).isEqualTo(response);
    }

    @Test
    void isEnrolledShouldReturnBooleanResult() {
        when(enrollmentService.isEnrolled(1001, 2001)).thenReturn(true);

        ResponseEntity<Boolean> entity = enrollmentResource.isEnrolled(1001, 2001);

        assertThat(entity.getBody()).isTrue();
    }

    @Test
    void issueCertificateShouldReturnUpdatedResponse() {
        EnrollmentResponse response = response();
        when(enrollmentService.issueCertificate(1001, 2001)).thenReturn(response);

        ResponseEntity<EnrollmentResponse> entity = enrollmentResource.issueCertificate(1001, 2001);

        assertThat(entity.getBody()).isEqualTo(response);
    }

    @Test
    void getEnrollmentCountShouldReturnCount() {
        when(enrollmentService.getEnrollmentCount(2001)).thenReturn(7);

        ResponseEntity<Integer> entity = enrollmentResource.getEnrollmentCount(2001);

        assertThat(entity.getBody()).isEqualTo(7);
    }

    private EnrollmentResponse response() {
        return EnrollmentResponse.builder()
                .enrollmentId(1)
                .studentId(1001)
                .courseId(2001)
                .status(Enrollment.EnrollmentStatus.ACTIVE)
                .progressPercent(0)
                .certificateIssued(false)
                .build();
    }
}
