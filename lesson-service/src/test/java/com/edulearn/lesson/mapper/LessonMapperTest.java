package com.edulearn.lesson.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.edulearn.lesson.dto.CreateLessonRequest;
import com.edulearn.lesson.dto.LessonResponse;
import com.edulearn.lesson.dto.UpdateLessonRequest;
import com.edulearn.lesson.entity.Lesson;
import com.edulearn.lesson.entity.Resource;

class LessonMapperTest {

    private final LessonMapper lessonMapper = new LessonMapper(new ResourceMapper());

    @Test
    void toEntityAppliesDefaultsWhenOptionalValuesAreMissing() {
        CreateLessonRequest request = new CreateLessonRequest();
        request.setCourseId(11);
        request.setTitle("Intro");
        request.setContentType(Lesson.ContentType.VIDEO);
        request.setContentUrl("https://cdn.example.com/intro.mp4");
        request.setDescription("Welcome");

        Lesson lesson = lessonMapper.toEntity(request);

        assertThat(lesson.getCourseId()).isEqualTo(11);
        assertThat(lesson.getDurationMinutes()).isZero();
        assertThat(lesson.getOrderIndex()).isZero();
        assertThat(lesson.getIsPreview()).isFalse();
    }

    @Test
    void toResponseMapsNestedResources() {
        Lesson lesson = Lesson.builder()
            .lessonId(5)
            .courseId(22)
            .title("Advanced Topic")
            .contentType(Lesson.ContentType.PDF)
            .contentUrl("https://cdn.example.com/advanced.pdf")
            .durationMinutes(18)
            .orderIndex(2)
            .description("Deep dive")
            .isPreview(true)
            .createdAt(LocalDateTime.now().minusDays(1))
            .updatedAt(LocalDateTime.now())
            .build();

        Resource resource = Resource.builder()
            .resourceId(8)
            .lesson(lesson)
            .name("Cheat Sheet")
            .fileUrl("https://cdn.example.com/sheet.pdf")
            .fileType("PDF")
            .sizeKb(120L)
            .build();
        lesson.setResources(List.of(resource));

        LessonResponse response = lessonMapper.toResponse(lesson);

        assertThat(response.getLessonId()).isEqualTo(5);
        assertThat(response.getResources()).hasSize(1);
        assertThat(response.getResources().get(0).getResourceId()).isEqualTo(8);
        assertThat(response.getResources().get(0).getLessonId()).isEqualTo(5);
    }

    @Test
    void updateEntityOnlyTouchesProvidedFields() {
        Lesson lesson = Lesson.builder()
            .title("Old Title")
            .contentType(Lesson.ContentType.VIDEO)
            .contentUrl("old-url")
            .durationMinutes(10)
            .orderIndex(1)
            .description("Old description")
            .isPreview(false)
            .build();
        UpdateLessonRequest request = new UpdateLessonRequest();
        request.setTitle("New Title");
        request.setDurationMinutes(25);
        request.setIsPreview(true);

        lessonMapper.updateEntity(request, lesson);

        assertThat(lesson.getTitle()).isEqualTo("New Title");
        assertThat(lesson.getDurationMinutes()).isEqualTo(25);
        assertThat(lesson.getIsPreview()).isTrue();
        assertThat(lesson.getContentUrl()).isEqualTo("old-url");
        assertThat(lesson.getDescription()).isEqualTo("Old description");
    }
    @Test
    void toEntity_shouldMapProvidedValues() {
        CreateLessonRequest request = new CreateLessonRequest();
        request.setCourseId(11);
        request.setTitle("Intro");
        request.setContentType(Lesson.ContentType.VIDEO);
        request.setDurationMinutes(15);
        request.setOrderIndex(5);
        request.setIsPreview(true);

        Lesson lesson = lessonMapper.toEntity(request);

        assertThat(lesson.getDurationMinutes()).isEqualTo(15);
        assertThat(lesson.getOrderIndex()).isEqualTo(5);
        assertThat(lesson.getIsPreview()).isTrue();
    }

    @Test
    void updateEntity_shouldNotUpdateFieldsWhenRequestValuesAreNull() {
        Lesson lesson = Lesson.builder()
            .title("Old Title")
            .contentType(Lesson.ContentType.VIDEO)
            .contentUrl("old-url")
            .durationMinutes(10)
            .orderIndex(1)
            .description("Old description")
            .isPreview(false)
            .build();
        UpdateLessonRequest request = new UpdateLessonRequest();

        lessonMapper.updateEntity(request, lesson);

        assertThat(lesson.getTitle()).isEqualTo("Old Title");
        assertThat(lesson.getContentType()).isEqualTo(Lesson.ContentType.VIDEO);
        assertThat(lesson.getContentUrl()).isEqualTo("old-url");
        assertThat(lesson.getDurationMinutes()).isEqualTo(10);
        assertThat(lesson.getOrderIndex()).isEqualTo(1);
        assertThat(lesson.getDescription()).isEqualTo("Old description");
        assertThat(lesson.getIsPreview()).isFalse();
    }

    @Test
    void updateEntity_shouldUpdateAllFieldsWhenRequestValuesAreProvided() {
        Lesson lesson = Lesson.builder()
            .title("Old Title")
            .contentType(Lesson.ContentType.VIDEO)
            .contentUrl("old-url")
            .durationMinutes(10)
            .orderIndex(1)
            .description("Old description")
            .isPreview(false)
            .build();
        UpdateLessonRequest request = new UpdateLessonRequest();
        request.setTitle("New Title");
        request.setContentType(Lesson.ContentType.PDF);
        request.setContentUrl("new-url");
        request.setDurationMinutes(20);
        request.setOrderIndex(2);
        request.setDescription("New description");
        request.setIsPreview(true);

        lessonMapper.updateEntity(request, lesson);

        assertThat(lesson.getTitle()).isEqualTo("New Title");
        assertThat(lesson.getContentType()).isEqualTo(Lesson.ContentType.PDF);
        assertThat(lesson.getContentUrl()).isEqualTo("new-url");
        assertThat(lesson.getDurationMinutes()).isEqualTo(20);
        assertThat(lesson.getOrderIndex()).isEqualTo(2);
        assertThat(lesson.getDescription()).isEqualTo("New description");
        assertThat(lesson.getIsPreview()).isTrue();
    }
    @Test
    void toResponse_shouldHandleEmptyResources() {
        Lesson lesson = Lesson.builder()
            .lessonId(1)
            .resources(List.of())
            .build();
        LessonResponse response = lessonMapper.toResponse(lesson);
        assertThat(response.getResources()).isEmpty();
    }
}
