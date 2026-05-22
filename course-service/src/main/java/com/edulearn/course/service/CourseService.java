package com.edulearn.course.service;

import com.edulearn.course.dto.CourseResponse;
import com.edulearn.course.dto.CreateCourseRequest;
import com.edulearn.course.dto.UpdateCourseRequest;

import java.util.List;

public interface CourseService {

    CourseResponse createCourse(CreateCourseRequest request, Integer instructorId);

    List<CourseResponse> getAllCourses();

    CourseResponse getCourseById(int courseId);

    List<CourseResponse> getCoursesByCategory(String category);

    List<CourseResponse> getCoursesByInstructor(int instructorId);

    List<CourseResponse> getCoursesByLevel(String level);

    List<CourseResponse> getCoursesByLanguage(String language);

    List<CourseResponse> searchCourses(String keyword);

    List<CourseResponse> getCoursesByMaxPrice(double price);

    CourseResponse updateCourse(int courseId, UpdateCourseRequest request);

    void publishCourse(int courseId);

    void unpublishCourse(int courseId);

    void approveCourse(int courseId);

    void rejectCourse(int courseId);

    void deleteCourse(int courseId);

    List<CourseResponse> getFeaturedCourses();
}