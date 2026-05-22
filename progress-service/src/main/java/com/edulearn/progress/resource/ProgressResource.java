package com.edulearn.progress.resource;

import com.edulearn.progress.dto.CertificateResponse;
import com.edulearn.progress.dto.ProgressResponse;
import com.edulearn.progress.dto.TrackProgressRequest;
import com.edulearn.progress.service.ProgressService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/v1")
@RequiredArgsConstructor
public class ProgressResource {

    private final ProgressService progressService;

    // ── PROGRESS ENDPOINTS ────────────────────────────────────

    // POST /v1/progress/track
    @PostMapping("/progress/track")
    public ResponseEntity<ProgressResponse> trackProgress(
            @Valid @RequestBody TrackProgressRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(progressService.trackProgress(request));
    }

    // PUT /v1/progress/complete/{studentId}/{courseId}/{lessonId}
    @PutMapping("/progress/complete/{studentId}/{courseId}/{lessonId}")
    public ResponseEntity<ProgressResponse> markComplete(
            @PathVariable Integer studentId,
            @PathVariable Integer courseId,
            @PathVariable Integer lessonId) {
        return ResponseEntity.ok(
                progressService.markLessonComplete(
                        studentId, courseId, lessonId));
    }

    // GET /v1/progress/course?studentId=1&courseId=1
    @GetMapping("/progress/course")
    public ResponseEntity<Map<String, Integer>> getCourseProgress(
            @RequestParam Integer studentId,
            @RequestParam Integer courseId) {
        return ResponseEntity.ok(Map.of(
                "progressPercent",
                progressService.getCourseProgress(studentId, courseId)));
    }

    // GET /v1/progress/lesson?studentId=1&lessonId=1
    @GetMapping("/progress/lesson")
    public ResponseEntity<ProgressResponse> getLessonProgress(
            @RequestParam Integer studentId,
            @RequestParam Integer lessonId) {
        return ResponseEntity.ok(
                progressService.getLessonProgress(studentId, lessonId));
    }

    // GET /v1/progress/student/{studentId}
    @GetMapping("/progress/student/{studentId}")
    public ResponseEntity<List<ProgressResponse>> getAllProgress(
            @PathVariable Integer studentId) {
        return ResponseEntity.ok(
                progressService.getAllProgressByStudent(studentId));
    }

    // ── CERTIFICATE ENDPOINTS ─────────────────────────────────

    // POST /v1/certificates/issue
    @PostMapping("/certificates/issue")
    public ResponseEntity<CertificateResponse> issueCertificate(
            @RequestParam Integer studentId,
            @RequestParam Integer courseId,
            @RequestParam String courseName,
            @RequestParam String instructorName) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(progressService.issueCertificate(
                        studentId, courseId, courseName, instructorName));
    }

    // GET /v1/certificates?studentId=1&courseId=1
    @GetMapping("/certificates")
    public ResponseEntity<CertificateResponse> getCertificate(
            @RequestParam Integer studentId,
            @RequestParam Integer courseId) {
        return ResponseEntity.ok(
                progressService.getCertificate(studentId, courseId));
    }

    // GET /v1/certificates/verify/{verificationCode}
    // PUBLIC - no login needed (spec section 2.4 & 6)
    @GetMapping("/certificates/verify/{verificationCode}")
    public ResponseEntity<CertificateResponse> verifyCertificate(
            @PathVariable String verificationCode) {
        return ResponseEntity.ok(
                progressService.verifyCertificate(verificationCode));
    }
}