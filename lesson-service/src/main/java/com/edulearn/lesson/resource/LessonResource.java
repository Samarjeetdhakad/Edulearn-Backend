package com.edulearn.lesson.resource;

import com.edulearn.lesson.dto.*;
import com.edulearn.lesson.service.LessonService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/v1/lessons")
@RequiredArgsConstructor
public class LessonResource {

    private final LessonService lessonService;

    // POST /v1/lessons
    @PostMapping
    public ResponseEntity<LessonResponse> addLesson(@Valid @RequestBody CreateLessonRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(lessonService.addLesson(request));
    }

    // GET /v1/lessons/course/{courseId}
    @GetMapping("/course/{courseId}")
    public ResponseEntity<List<LessonResponse>> getLessonsByCourse(@PathVariable Integer courseId) {
        return ResponseEntity.ok(lessonService.getLessonsByCourse(courseId));
    }

    // GET /v1/lessons/{lessonId}
    @GetMapping("/{lessonId}")
    public ResponseEntity<LessonResponse> getLessonById(@PathVariable Integer lessonId) {
        return ResponseEntity.ok(lessonService.getLessonById(lessonId));
    }

    // GET /v1/lessons/preview/{courseId}
    @GetMapping("/preview/{courseId}")
    public ResponseEntity<List<LessonResponse>> getPreviewLessons(@PathVariable Integer courseId) {
        return ResponseEntity.ok(lessonService.getPreviewLessons(courseId));
    }

    // GET /v1/lessons/count/{courseId}
    @GetMapping("/count/{courseId}")
    public ResponseEntity<Integer> countLessons(@PathVariable Integer courseId) {
        return ResponseEntity.ok(lessonService.countLessonsByCourse(courseId));
    }

    // PUT /v1/lessons/{lessonId}
    @PutMapping("/{lessonId}")
    public ResponseEntity<LessonResponse> updateLesson(@PathVariable Integer lessonId,
                                                        @Valid @RequestBody UpdateLessonRequest request) {
        return ResponseEntity.ok(lessonService.updateLesson(lessonId, request));
    }

    // PUT /v1/lessons/reorder/{courseId}
    @PutMapping("/reorder/{courseId}")
    public ResponseEntity<List<LessonResponse>> reorderLessons(@PathVariable Integer courseId,
                                                                @RequestBody List<Integer> orderedLessonIds) {
        return ResponseEntity.ok(lessonService.reorderLessons(courseId, orderedLessonIds));
    }

    // DELETE /v1/lessons/{lessonId}
    @DeleteMapping("/{lessonId}")
    public ResponseEntity<String> deleteLesson(@PathVariable Integer lessonId) {
        lessonService.deleteLesson(lessonId);
        return ResponseEntity.ok("Lesson deleted successfully");
    }

    // POST /v1/lessons/{lessonId}/resources
    @PostMapping("/{lessonId}/resources")
    public ResponseEntity<ResourceResponse> addResource(@PathVariable Integer lessonId,
                                                         @Valid @RequestBody AddResourceRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(lessonService.addResource(lessonId, request));
    }

    // DELETE /v1/lessons/resources/{resourceId}
    @DeleteMapping("/resources/{resourceId}")
    public ResponseEntity<String> removeResource(@PathVariable Integer resourceId) {
        lessonService.removeResource(resourceId);
        return ResponseEntity.ok("Resource removed successfully");
    }
}