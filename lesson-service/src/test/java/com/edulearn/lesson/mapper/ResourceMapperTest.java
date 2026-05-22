package com.edulearn.lesson.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

import com.edulearn.lesson.dto.AddResourceRequest;
import com.edulearn.lesson.dto.ResourceResponse;
import com.edulearn.lesson.entity.Lesson;
import com.edulearn.lesson.entity.Resource;

class ResourceMapperTest {

    private final ResourceMapper resourceMapper = new ResourceMapper();

    @Test
    void toEntityMapsRequestAndParentLesson() {
        Lesson lesson = Lesson.builder().lessonId(14).build();
        AddResourceRequest request = new AddResourceRequest();
        request.setName("Worksheet");
        request.setFileUrl("https://cdn.example.com/worksheet.pdf");
        request.setFileType("PDF");
        request.setSizeKb(64L);

        Resource resource = resourceMapper.toEntity(request, lesson);

        assertThat(resource.getLesson()).isSameAs(lesson);
        assertThat(resource.getName()).isEqualTo("Worksheet");
        assertThat(resource.getFileUrl()).contains("worksheet.pdf");
        assertThat(resource.getSizeKb()).isEqualTo(64L);
    }

    @Test
    void toResponseMapsLessonIdAndMetadata() {
        Lesson lesson = Lesson.builder().lessonId(14).build();
        Resource resource = Resource.builder()
            .resourceId(3)
            .lesson(lesson)
            .name("Worksheet")
            .fileUrl("https://cdn.example.com/worksheet.pdf")
            .fileType("PDF")
            .sizeKb(64L)
            .uploadedAt(LocalDateTime.now())
            .build();

        ResourceResponse response = resourceMapper.toResponse(resource);

        assertThat(response.getResourceId()).isEqualTo(3);
        assertThat(response.getLessonId()).isEqualTo(14);
        assertThat(response.getFileType()).isEqualTo("PDF");
    }
}
