package com.edulearn.lesson.serviceimpl;

import com.edulearn.lesson.dto.*;
import com.edulearn.lesson.entity.Lesson;
import com.edulearn.lesson.entity.Resource;
import com.edulearn.lesson.mapper.LessonMapper;
import com.edulearn.lesson.mapper.ResourceMapper;
import com.edulearn.lesson.repository.LessonRepository;
import com.edulearn.lesson.repository.ResourceRepository;
import com.edulearn.lesson.service.LessonService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class LessonServiceImpl implements LessonService {

    private final LessonRepository lessonRepository;
    private final ResourceRepository resourceRepository;
    private final LessonMapper lessonMapper;
    private final ResourceMapper resourceMapper;

    // ─── ADD LESSON ──────────────────────────────────────────
    @Override
    public LessonResponse addLesson(CreateLessonRequest request) {
        Lesson lesson = lessonMapper.toEntity(request);
        Lesson saved = lessonRepository.save(lesson);
        log.info("Lesson added: {} for courseId: {}", saved.getLessonId(), saved.getCourseId());
        return lessonMapper.toResponse(saved);
    }

    // ─── GET LESSONS BY COURSE ───────────────────────────────
    @Override
    public List<LessonResponse> getLessonsByCourse(Integer courseId) {
        return lessonRepository.findByCourseIdOrderByOrderIndex(courseId)
                .stream()
                .map(lessonMapper::toResponse)
                .collect(Collectors.toList());
    }

    // ─── GET LESSON BY ID ────────────────────────────────────
    @Override
    public LessonResponse getLessonById(Integer lessonId) {
        Lesson lesson = lessonRepository.findById(lessonId)
                .orElseThrow(() -> new RuntimeException("Lesson not found: " + lessonId));
        return lessonMapper.toResponse(lesson);
    }

    // ─── UPDATE LESSON ───────────────────────────────────────
    @Override
    public LessonResponse updateLesson(Integer lessonId, UpdateLessonRequest request) {
        Lesson existing = lessonRepository.findById(lessonId)
                .orElseThrow(() -> new RuntimeException("Lesson not found: " + lessonId));
        lessonMapper.updateEntity(request, existing);
        Lesson updated = lessonRepository.save(existing);
        log.info("Lesson updated: {}", lessonId);
        return lessonMapper.toResponse(updated);
    }

    // ─── DELETE LESSON ───────────────────────────────────────
    @Override
    public void deleteLesson(Integer lessonId) {
        lessonRepository.deleteById(lessonId);
        log.info("Lesson deleted: {}", lessonId);
    }

    // ─── REORDER LESSONS ─────────────────────────────────────
    @Override
    @Transactional
    public List<LessonResponse> reorderLessons(Integer courseId, List<Integer> orderedLessonIds) {
        List<Lesson> lessons = lessonRepository.findByCourseId(courseId);
        for (int i = 0; i < orderedLessonIds.size(); i++) {
            final int index = i;
            lessons.stream()
                    .filter(l -> l.getLessonId().equals(orderedLessonIds.get(index)))
                    .findFirst()
                    .ifPresent(l -> {
                        l.setOrderIndex(index);
                        lessonRepository.save(l);
                    });
        }
        log.info("Lessons reordered for courseId: {}", courseId);
        return getLessonsByCourse(courseId);
    }

    // ─── ADD RESOURCE ────────────────────────────────────────
    @Override
    public ResourceResponse addResource(Integer lessonId, AddResourceRequest request) {
        Lesson lesson = lessonRepository.findById(lessonId)
                .orElseThrow(() -> new RuntimeException("Lesson not found: " + lessonId));
        Resource resource = resourceMapper.toEntity(request, lesson);
        Resource saved = resourceRepository.save(resource);
        log.info("Resource added to lessonId: {}", lessonId);
        return resourceMapper.toResponse(saved);
    }

    // ─── REMOVE RESOURCE ─────────────────────────────────────
    @Override
    public void removeResource(Integer resourceId) {
        resourceRepository.deleteById(resourceId);
        log.info("Resource deleted: {}", resourceId);
    }

    // ─── GET PREVIEW LESSONS ─────────────────────────────────
    @Override
    public List<LessonResponse> getPreviewLessons(Integer courseId) {
        return lessonRepository.findByCourseIdAndIsPreviewTrue(courseId)
                .stream()
                .map(lessonMapper::toResponse)
                .collect(Collectors.toList());
    }

    // ─── COUNT LESSONS BY COURSE ─────────────────────────────
    @Override
    public int countLessonsByCourse(Integer courseId) {
        return lessonRepository.countByCourseId(courseId);
    }
}