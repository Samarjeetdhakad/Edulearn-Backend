package com.edulearn.course.controller;

import com.edulearn.course.dto.CourseResponse;
import com.edulearn.course.dto.CreateCourseRequest;
import com.edulearn.course.dto.UpdateCourseRequest;
import com.edulearn.course.service.CourseService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/v1/courses")
@RequiredArgsConstructor
public class CourseResource {

    private final CourseService courseService;

    // POST /v1/courses
    @PostMapping
    public ResponseEntity<CourseResponse> createCourse(@Valid @RequestBody CreateCourseRequest request, @RequestHeader("X-Auth-User-Id") String userId) {
       Integer instructorId = Integer.parseInt(userId);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(courseService.createCourse(request, instructorId ));
    }

    // GET /v1/courses
    @GetMapping
    public ResponseEntity<List<CourseResponse>> getAllCourses() {
        return ResponseEntity.ok(courseService.getAllCourses());
    }

    // GET /v1/courses/{courseId}
    @GetMapping("/{courseId}")
    public ResponseEntity<CourseResponse> getCourseById(@PathVariable int courseId) {
        return ResponseEntity.ok(courseService.getCourseById(courseId));
    }

    // GET /v1/courses/featured
    @GetMapping("/featured")
    public ResponseEntity<List<CourseResponse>> getFeaturedCourses() {
        return ResponseEntity.ok(courseService.getFeaturedCourses());
    }

    // GET /v1/courses/search?keyword=java
    @GetMapping("/search")
    public ResponseEntity<List<CourseResponse>> searchCourses(@RequestParam String keyword) {
        return ResponseEntity.ok(courseService.searchCourses(keyword));
    }

    // GET /v1/courses/category/{category}
    @GetMapping("/category/{category}")
    public ResponseEntity<List<CourseResponse>> getCoursesByCategory(@PathVariable String category) {
        return ResponseEntity.ok(courseService.getCoursesByCategory(category));
    }

    // GET /v1/courses/instructor/{instructorId}
    @GetMapping("/instructor/{instructorId}")
    public ResponseEntity<List<CourseResponse>> getCoursesByInstructor(@PathVariable int instructorId) {
        return ResponseEntity.ok(courseService.getCoursesByInstructor(instructorId));
    }

    // GET /v1/courses/level/{level}
    @GetMapping("/level/{level}")
    public ResponseEntity<List<CourseResponse>> getCoursesByLevel(@PathVariable String level) {
        return ResponseEntity.ok(courseService.getCoursesByLevel(level));
    }

    // GET /v1/courses/language/{language}
    @GetMapping("/language/{language}")
    public ResponseEntity<List<CourseResponse>> getCoursesByLanguage(@PathVariable String language) {
        return ResponseEntity.ok(courseService.getCoursesByLanguage(language));
    }

    // GET /v1/courses/price?max=999
    @GetMapping("/price")
    public ResponseEntity<List<CourseResponse>> getCoursesByMaxPrice(@RequestParam double max) {
        return ResponseEntity.ok(courseService.getCoursesByMaxPrice(max));
    }

    // PUT /v1/courses/{courseId}
    @PutMapping("/{courseId}")
    public ResponseEntity<CourseResponse> updateCourse(@PathVariable int courseId,
                                                        @Valid @RequestBody UpdateCourseRequest request) {
        return ResponseEntity.ok(courseService.updateCourse(courseId, request));
    }

    // PUT /v1/courses/{courseId}/publish
    @PutMapping("/{courseId}/publish")
    public ResponseEntity<String> publishCourse(@PathVariable int courseId) {
        courseService.publishCourse(courseId);
        return ResponseEntity.ok("Course published successfully");
    }

    // PUT /v1/courses/{courseId}/unpublish
    @PutMapping("/{courseId}/unpublish")
    public ResponseEntity<String> unpublishCourse(@PathVariable int courseId) {
        courseService.unpublishCourse(courseId);
        return ResponseEntity.ok("Course unpublished successfully");
    }

    // PUT /v1/courses/{courseId}/approve
    @PutMapping("/{courseId}/approve")
    public ResponseEntity<String> approveCourse(@PathVariable int courseId) {
        courseService.approveCourse(courseId);
        return ResponseEntity.ok("Course approved successfully");
    }

    // PUT /v1/courses/{courseId}/reject
    @PutMapping("/{courseId}/reject")
    public ResponseEntity<String> rejectCourse(@PathVariable int courseId) {
        courseService.rejectCourse(courseId);
        return ResponseEntity.ok("Course rejected successfully");
    }

    // DELETE /v1/courses/{courseId}
    @DeleteMapping("/{courseId}")
    public ResponseEntity<String> deleteCourse(@PathVariable int courseId) {
        courseService.deleteCourse(courseId);
        return ResponseEntity.ok("Course deleted successfully");
    }
}