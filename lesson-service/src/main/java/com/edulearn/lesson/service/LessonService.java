package com.edulearn.lesson.service;

import com.edulearn.lesson.dto.*;

import java.util.List;

public interface LessonService {

    LessonResponse addLesson(CreateLessonRequest request);

    List<LessonResponse> getLessonsByCourse(Integer courseId);

    LessonResponse getLessonById(Integer lessonId);

    LessonResponse updateLesson(Integer lessonId, UpdateLessonRequest request);

    void deleteLesson(Integer lessonId);

    List<LessonResponse> reorderLessons(Integer courseId, List<Integer> orderedLessonIds);

    ResourceResponse addResource(Integer lessonId, AddResourceRequest request);

    void removeResource(Integer resourceId);

    List<LessonResponse> getPreviewLessons(Integer courseId);

    int countLessonsByCourse(Integer courseId);
}