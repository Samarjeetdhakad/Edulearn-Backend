package com.edulearn.lesson.serviceimpl;

import com.edulearn.lesson.dto.AddResourceRequest;
import com.edulearn.lesson.dto.CreateLessonRequest;
import com.edulearn.lesson.dto.LessonResponse;
import com.edulearn.lesson.dto.ResourceResponse;
import com.edulearn.lesson.dto.UpdateLessonRequest;
import com.edulearn.lesson.entity.Lesson;
import com.edulearn.lesson.entity.Resource;
import com.edulearn.lesson.mapper.LessonMapper;
import com.edulearn.lesson.mapper.ResourceMapper;
import com.edulearn.lesson.repository.LessonRepository;
import com.edulearn.lesson.repository.ResourceRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LessonServiceImplTest {

    @Mock
    private LessonRepository lessonRepository;

    @Mock
    private ResourceRepository resourceRepository;

    @Mock
    private LessonMapper lessonMapper;

    @Mock
    private ResourceMapper resourceMapper;

    @InjectMocks
    private LessonServiceImpl lessonService;

    @Test
    void addLessonShouldSaveAndReturnMappedResponse() {
        CreateLessonRequest request = new CreateLessonRequest();
        request.setCourseId(10);
        request.setTitle("Introduction");
        request.setContentType(Lesson.ContentType.VIDEO);
        request.setContentUrl("https://cdn.example.com/intro.mp4");
        request.setDurationMinutes(12);
        request.setOrderIndex(1);
        request.setDescription("Course intro");
        request.setIsPreview(true);

        Lesson mapped = baseLesson();
        Lesson saved = baseLesson();
        saved.setLessonId(1);
        LessonResponse response = lessonResponse(saved);

        when(lessonMapper.toEntity(request)).thenReturn(mapped);
        when(lessonRepository.save(mapped)).thenReturn(saved);
        when(lessonMapper.toResponse(saved)).thenReturn(response);

        LessonResponse result = lessonService.addLesson(request);

        verify(lessonRepository).save(mapped);
        assertThat(result.getLessonId()).isEqualTo(1);
        assertThat(result.getTitle()).isEqualTo("Introduction");
        assertThat(result.getIsPreview()).isTrue();
    }

    @Test
    void getLessonsByCourseShouldReturnMappedLessonsInOrder() {
        Lesson first = baseLesson();
        first.setLessonId(1);
        first.setOrderIndex(0);
        Lesson second = baseLesson();
        second.setLessonId(2);
        second.setTitle("Deep Dive");
        second.setOrderIndex(1);

        when(lessonRepository.findByCourseIdOrderByOrderIndex(10)).thenReturn(List.of(first, second));
        when(lessonMapper.toResponse(first)).thenReturn(lessonResponse(first));
        when(lessonMapper.toResponse(second)).thenReturn(lessonResponse(second));

        List<LessonResponse> result = lessonService.getLessonsByCourse(10);

        assertThat(result).hasSize(2);
        assertThat(result).extracting(LessonResponse::getTitle)
                .containsExactly("Introduction", "Deep Dive");
    }

    @Test
    void getLessonByIdShouldReturnMappedLesson() {
        Lesson lesson = baseLesson();
        lesson.setLessonId(5);
        LessonResponse response = lessonResponse(lesson);

        when(lessonRepository.findById(5)).thenReturn(Optional.of(lesson));
        when(lessonMapper.toResponse(lesson)).thenReturn(response);

        LessonResponse result = lessonService.getLessonById(5);

        assertThat(result.getLessonId()).isEqualTo(5);
        assertThat(result.getCourseId()).isEqualTo(10);
    }

    @Test
    void getLessonByIdShouldThrowWhenMissing() {
        when(lessonRepository.findById(99)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> lessonService.getLessonById(99));

        assertThat(exception.getMessage()).isEqualTo("Lesson not found: 99");
    }

    @Test
    void updateLessonShouldApplyChangesAndReturnMappedResponse() {
        Lesson existing = baseLesson();
        existing.setLessonId(8);
        UpdateLessonRequest request = new UpdateLessonRequest();
        request.setTitle("Updated Lesson");
        request.setDurationMinutes(20);

        Lesson updated = baseLesson();
        updated.setLessonId(8);
        updated.setTitle("Updated Lesson");
        updated.setDurationMinutes(20);
        LessonResponse response = lessonResponse(updated);

        when(lessonRepository.findById(8)).thenReturn(Optional.of(existing));
        when(lessonRepository.save(existing)).thenReturn(updated);
        when(lessonMapper.toResponse(updated)).thenReturn(response);

        LessonResponse result = lessonService.updateLesson(8, request);

        verify(lessonMapper).updateEntity(request, existing);
        assertThat(result.getTitle()).isEqualTo("Updated Lesson");
        assertThat(result.getDurationMinutes()).isEqualTo(20);
    }

    @Test
    void updateLesson_shouldThrowWhenLessonDoesNotExist() {
        UpdateLessonRequest request = new UpdateLessonRequest();
        when(lessonRepository.findById(99)).thenReturn(Optional.empty());
        RuntimeException exception = assertThrows(RuntimeException.class, () -> lessonService.updateLesson(99, request));

        assertThat(exception.getMessage()).isEqualTo("Lesson not found: 99");
    }

    @Test
    void deleteLessonShouldDeleteById() {
        lessonService.deleteLesson(7);

        verify(lessonRepository).deleteById(7);
    }

    @Test
    void reorderLessonsShouldUpdateOrderIndexesAndReturnOrderedLessons() {
        Lesson lessonOne = baseLesson();
        lessonOne.setLessonId(1);
        lessonOne.setOrderIndex(5);
        Lesson lessonTwo = baseLesson();
        lessonTwo.setLessonId(2);
        lessonTwo.setTitle("Deep Dive");
        lessonTwo.setOrderIndex(6);

        when(lessonRepository.findByCourseId(10)).thenReturn(List.of(lessonOne, lessonTwo));
        when(lessonRepository.findByCourseIdOrderByOrderIndex(10)).thenReturn(List.of(lessonTwo, lessonOne));
        when(lessonMapper.toResponse(lessonTwo)).thenReturn(lessonResponse(lessonTwo));
        when(lessonMapper.toResponse(lessonOne)).thenReturn(lessonResponse(lessonOne));

        List<LessonResponse> result = lessonService.reorderLessons(10, List.of(2, 1));

        assertThat(lessonTwo.getOrderIndex()).isEqualTo(0);
        assertThat(lessonOne.getOrderIndex()).isEqualTo(1);
        verify(lessonRepository).save(lessonTwo);
        verify(lessonRepository).save(lessonOne);
        assertThat(result).hasSize(2);
    }

    @Test
    void reorderLessons_shouldReturnEmptyListWhenNoIdsProvided() {
        List<LessonResponse> result = lessonService.reorderLessons(10, List.of());
        assertThat(result).isEmpty();
    }

    @Test
    void addResourceShouldSaveAndReturnMappedResponse() {
        Lesson lesson = baseLesson();
        lesson.setLessonId(3);
        AddResourceRequest request = new AddResourceRequest();
        request.setName("Slides");
        request.setFileUrl("https://cdn.example.com/slides.pdf");
        request.setFileType("PDF");
        request.setSizeKb(256L);

        Resource mapped = baseResource(lesson);
        Resource saved = baseResource(lesson);
        saved.setResourceId(9);
        ResourceResponse response = resourceResponse(saved);

        when(lessonRepository.findById(3)).thenReturn(Optional.of(lesson));
        when(resourceMapper.toEntity(request, lesson)).thenReturn(mapped);
        when(resourceRepository.save(mapped)).thenReturn(saved);
        when(resourceMapper.toResponse(saved)).thenReturn(response);

        ResourceResponse result = lessonService.addResource(3, request);

        verify(resourceRepository).save(mapped);
        assertThat(result.getResourceId()).isEqualTo(9);
        assertThat(result.getLessonId()).isEqualTo(3);
        assertThat(result.getName()).isEqualTo("Slides");
    }

    @Test
    void addResourceShouldThrowWhenLessonMissing() {
        AddResourceRequest request = new AddResourceRequest();
        request.setName("Slides");
        when(lessonRepository.findById(30)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> lessonService.addResource(30, request));

        assertThat(exception.getMessage()).isEqualTo("Lesson not found: 30");
        verify(resourceRepository, never()).save(any(Resource.class));
    }

    @Test
    void removeResourceShouldDeleteById() {
        lessonService.removeResource(12);

        verify(resourceRepository).deleteById(12);
    }

    @Test
    void getPreviewLessonsShouldReturnMappedPreviewLessons() {
        Lesson lesson = baseLesson();
        lesson.setLessonId(1);
        lesson.setIsPreview(true);

        when(lessonRepository.findByCourseIdAndIsPreviewTrue(10)).thenReturn(List.of(lesson));
        when(lessonMapper.toResponse(lesson)).thenReturn(lessonResponse(lesson));

        List<LessonResponse> result = lessonService.getPreviewLessons(10);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getIsPreview()).isTrue();
    }

    @Test
    void countLessonsByCourseShouldReturnRepositoryCount() {
        when(lessonRepository.countByCourseId(10)).thenReturn(4);

        int result = lessonService.countLessonsByCourse(10);

        assertThat(result).isEqualTo(4);
    }

    private Lesson baseLesson() {
        return Lesson.builder()
                .lessonId(1)
                .courseId(10)
                .title("Introduction")
                .contentType(Lesson.ContentType.VIDEO)
                .contentUrl("https://cdn.example.com/intro.mp4")
                .durationMinutes(12)
                .orderIndex(0)
                .description("Course intro")
                .isPreview(true)
                .build();
    }

    private Resource baseResource(Lesson lesson) {
        return Resource.builder()
                .resourceId(1)
                .lesson(lesson)
                .name("Slides")
                .fileUrl("https://cdn.example.com/slides.pdf")
                .fileType("PDF")
                .sizeKb(256L)
                .build();
    }

    private LessonResponse lessonResponse(Lesson lesson) {
        return LessonResponse.builder()
                .lessonId(lesson.getLessonId())
                .courseId(lesson.getCourseId())
                .title(lesson.getTitle())
                .contentType(lesson.getContentType())
                .contentUrl(lesson.getContentUrl())
                .durationMinutes(lesson.getDurationMinutes())
                .orderIndex(lesson.getOrderIndex())
                .description(lesson.getDescription())
                .isPreview(lesson.getIsPreview())
                .resources(List.of())
                .build();
    }

    private ResourceResponse resourceResponse(Resource resource) {
        return ResourceResponse.builder()
                .resourceId(resource.getResourceId())
                .lessonId(resource.getLesson().getLessonId())
                .name(resource.getName())
                .fileUrl(resource.getFileUrl())
                .fileType(resource.getFileType())
                .sizeKb(resource.getSizeKb())
                .build();
    }
}
