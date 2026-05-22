package com.edulearn.enrollment.controller;

import com.edulearn.enrollment.dto.EnrollRequest;
import com.edulearn.enrollment.dto.EnrollmentResponse;
import com.edulearn.enrollment.dto.UpdateProgressRequest;
import com.edulearn.enrollment.service.EnrollmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/v1/enrollments")
@RequiredArgsConstructor
public class EnrollmentResource {

    private final EnrollmentService enrollmentService;

    // POST /v1/enrollments
    @PostMapping
    public ResponseEntity<EnrollmentResponse> enroll(
            @Valid @RequestBody EnrollRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(enrollmentService.enroll(request));
    }

    // DELETE /v1/enrollments/{enrollmentId}
    @DeleteMapping("/{enrollmentId}")
    public ResponseEntity<String> unenroll(@PathVariable Integer enrollmentId) {
        enrollmentService.unenroll(enrollmentId);
        return ResponseEntity.ok("Unenrolled successfully");
    }

    // DELETE /v1/enrollments/{studentId}/{courseId}
    @DeleteMapping("/{studentId}/{courseId}")
    public ResponseEntity<String> removeStudent(
            @PathVariable Integer studentId,
            @PathVariable Integer courseId) {
        enrollmentService.unenroll(studentId, courseId);
        return ResponseEntity.ok("Student removed from course successfully");
    }

    // GET /v1/enrollments/student/{studentId}
    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<EnrollmentResponse>> getByStudent(
            @PathVariable Integer studentId) {
        return ResponseEntity.ok(
                enrollmentService.getEnrollmentsByStudent(studentId));
    }

    // GET /v1/enrollments/course/{courseId}
    @GetMapping("/course/{courseId}")
    public ResponseEntity<List<EnrollmentResponse>> getByCourse(
            @PathVariable Integer courseId) {
        return ResponseEntity.ok(
                enrollmentService.getEnrollmentsByCourse(courseId));
    }

    // GET /v1/enrollments/all
    @GetMapping("/all")
    public ResponseEntity<List<EnrollmentResponse>> getAll() {
        return ResponseEntity.ok(enrollmentService.getAllEnrollments());
    }

    // PUT /v1/enrollments/progress
    @PutMapping("/progress")
    public ResponseEntity<EnrollmentResponse> updateProgress(
            @Valid @RequestBody UpdateProgressRequest request) {
        return ResponseEntity.ok(enrollmentService.updateProgress(request));
    }

    // PUT /v1/enrollments/complete/{studentId}/{courseId}
    @PutMapping("/complete/{studentId}/{courseId}")
    public ResponseEntity<EnrollmentResponse> markComplete(
            @PathVariable Integer studentId,
            @PathVariable Integer courseId) {
        return ResponseEntity.ok(
                enrollmentService.markComplete(studentId, courseId));
    }

    // GET /v1/enrollments/check?studentId=1&courseId=2
    @GetMapping("/check")
    public ResponseEntity<Boolean> isEnrolled(
            @RequestParam Integer studentId,
            @RequestParam Integer courseId) {
        return ResponseEntity.ok(enrollmentService.isEnrolled(studentId, courseId));
    }

    // POST /v1/enrollments/certificate/{studentId}/{courseId}
    @PostMapping("/certificate/{studentId}/{courseId}")
    public ResponseEntity<EnrollmentResponse> issueCertificate(
            @PathVariable Integer studentId,
            @PathVariable Integer courseId) {
        return ResponseEntity.ok(
                enrollmentService.issueCertificate(studentId, courseId));
    }

    // GET /v1/enrollments/count/{courseId}
    @GetMapping("/count/{courseId}")
    public ResponseEntity<Integer> getEnrollmentCount(
            @PathVariable Integer courseId) {
        return ResponseEntity.ok(enrollmentService.getEnrollmentCount(courseId));
    }
}