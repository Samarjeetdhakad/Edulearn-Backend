package com.edulearn.course.serviceimpl;

import com.edulearn.course.dto.CourseResponse;
import com.edulearn.course.dto.CreateCourseRequest;
import com.edulearn.course.dto.UpdateCourseRequest;
import com.edulearn.course.entity.Course;
import com.edulearn.course.mapper.CourseMapper;
import com.edulearn.course.repository.CourseRepository;
import com.edulearn.course.service.CourseService;
import com.edulearn.course.producer.NotificationProducer;
import com.edulearn.course.dto.SendNotificationRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;


import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class CourseServiceImpl implements CourseService {

    private final CourseRepository courseRepository;
    private final CourseMapper courseMapper;
    private final NotificationProducer notificationProducer;

    // ─── CREATE ──────────────────────────────────────────────
//    @Override
    @Override
    public CourseResponse createCourse(CreateCourseRequest request, Integer instructorId) {
        Course course = courseMapper.toEntity(request);
        course.setInstructorId(instructorId);

        Course saved = courseRepository.save(course);
        log.info("Course created by instructor: {}", instructorId);
        return courseMapper.toResponse(saved);
    }

    // ─── GET ALL ────────────────────────────────────────────
//    @Override
    @Override
    public List<CourseResponse> getAllCourses() {
        return courseRepository.findAll()
                .stream()
                .map(courseMapper::toResponse)
                .collect(Collectors.toList());
    }

    // ─── GET BY ID ───────────────────────────────────────────
    @Override
//    @Override
    public CourseResponse getCourseById(int courseId) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found: " + courseId));
        return courseMapper.toResponse(course);
    }

    // ─── GET BY CATEGORY ─────────────────────────────────────
    @Override
    public List<CourseResponse> getCoursesByCategory(String category) {
        return courseRepository.findByCategory(category)
                .stream()
                .map(courseMapper::toResponse)
                .collect(Collectors.toList());
    }

    // ─── GET BY INSTRUCTOR ───────────────────────────────────
    @Override
    public List<CourseResponse> getCoursesByInstructor(int instructorId) {
        return courseRepository.findByInstructorId(instructorId)
                .stream()
                .map(courseMapper::toResponse)
                .collect(Collectors.toList());
    }

    // ─── GET BY LEVEL ────────────────────────────────────────
    @Override
    public List<CourseResponse> getCoursesByLevel(String level) {
        Course.Level courseLevel = Course.Level.valueOf(level.toUpperCase());
        return courseRepository.findByLevel(courseLevel)
                .stream()
                .map(courseMapper::toResponse)
                .collect(Collectors.toList());
    }

    // ─── GET BY LANGUAGE ─────────────────────────────────────
    @Override
    public List<CourseResponse> getCoursesByLanguage(String language) {
        return courseRepository.findByLanguage(language)
                .stream()
                .map(courseMapper::toResponse)
                .collect(Collectors.toList());
    }

    // ─── SEARCH ──────────────────────────────────────────────
    @Override
    public List<CourseResponse> searchCourses(String keyword) {
        log.info("Searching courses: {}", keyword);
        return courseRepository.searchByKeyword(keyword)
                .stream()
                .map(courseMapper::toResponse)
                .collect(Collectors.toList());
    }

    // ─── GET BY MAX PRICE ────────────────────────────────────
    @Override
    public List<CourseResponse> getCoursesByMaxPrice(double price) {
        return courseRepository.findByPriceLessThanEqual(price)
                .stream()
                .map(courseMapper::toResponse)
                .collect(Collectors.toList());
    }

    // ─── UPDATE ──────────────────────────────────────────────
//    @Override
    @Override
    public CourseResponse updateCourse(int courseId, UpdateCourseRequest request) {
        Course existing = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found: " + courseId));
        courseMapper.updateEntity(request, existing);
        Course updated = courseRepository.save(existing);
        log.info("Course updated: {}", courseId);
        return courseMapper.toResponse(updated);
    }

    // ─── PUBLISH (Direct Publication) ───────────────────────
    @Override
    public void publishCourse(int courseId) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found: " + courseId));
        course.setApprovalStatus(Course.ApprovalStatus.APPROVED);
        course.setIsPublished(true); // Direct publish
        courseRepository.save(course);
        log.info("Course published directly by instructor: {}", courseId);

        // Notify all users about new course (Broadcast)
        try {
            notificationProducer.sendNotification(SendNotificationRequest.builder()
                    .userId(-1) // Special value for BROADCAST to all users
                    .type("COURSE")
                    .title("New Course Available!")
                    .message("Check out our latest course: " + course.getTitle())
                    .relatedEntityId(courseId)
                    .relatedEntityType("COURSE")
                    .build());
        } catch (Exception e) {
            log.error("Failed to send publication notification: {}", e.getMessage());
        }
    }

    // ─── UNPUBLISH ───────────────────────────────────────────
    @Override
    public void unpublishCourse(int courseId) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found: " + courseId));
        course.setIsPublished(false);
        course.setApprovalStatus(Course.ApprovalStatus.DRAFT); // Revert to draft
        courseRepository.save(course);
        log.info("Course unpublished and reverted to DRAFT: {}", courseId);
    }

    // ─── APPROVE (Actually Publishes) ────────────────────────
    @Override
    public void approveCourse(int courseId) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found: " + courseId));
        course.setApprovalStatus(Course.ApprovalStatus.APPROVED);
        course.setIsPublished(true); // Now visible to students
        courseRepository.save(course);
        log.info("Course approved and PUBLISHED: {}", courseId);

        // Notify all users about new course (Broadcast)
        notificationProducer.sendNotification(SendNotificationRequest.builder()
                .userId(-1) // Special value for BROADCAST
                .type("COURSE")
                .title("New Course Available!")
                .message("Check out our latest course: " + course.getTitle())
                .relatedEntityId(courseId)
                .relatedEntityType("COURSE")
                .build());
    }

    // ─── REJECT ──────────────────────────────────────────────
    @Override
    public void rejectCourse(int courseId) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found: " + courseId));
        course.setApprovalStatus(Course.ApprovalStatus.REJECTED);
        course.setIsPublished(false);
        courseRepository.save(course);
        log.info("Course rejected: {}", courseId);
    }

    // ─── DELETE ──────────────────────────────────────────────
//    @Override
    @Override
    public void deleteCourse(int courseId) {
        courseRepository.deleteById(courseId);
        log.info("Course deleted: {}", courseId);
    }

    // ─── FEATURED ────────────────────────────────────────────
    @Override
    public List<CourseResponse> getFeaturedCourses() {
        return courseRepository.findTop6ByIsPublishedTrueOrderByCreatedAtDesc()
                .stream()
                .map(courseMapper::toResponse)
                .collect(Collectors.toList());
    }
}