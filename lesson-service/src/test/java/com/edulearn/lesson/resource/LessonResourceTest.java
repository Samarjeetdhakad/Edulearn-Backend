package com.edulearn.lesson.resource;

import com.edulearn.lesson.dto.AddResourceRequest;
import com.edulearn.lesson.dto.CreateLessonRequest;
import com.edulearn.lesson.dto.LessonResponse;
import com.edulearn.lesson.dto.ResourceResponse;
import com.edulearn.lesson.dto.UpdateLessonRequest;
import com.edulearn.lesson.entity.Lesson;
import com.edulearn.lesson.exception.GlobalExceptionHandler;
import com.edulearn.lesson.service.LessonService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class LessonResourceTest {

    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    private final LessonService lessonService = mock(LessonService.class);

    @BeforeEach
    void setUp() {
        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();
        mockMvc = MockMvcBuilders.standaloneSetup(new LessonResource(lessonService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .setValidator(validator)
                .build();
    }

    @Test
    void addLessonShouldReturnCreatedResponse() throws Exception {
        CreateLessonRequest request = new CreateLessonRequest();
        request.setCourseId(10);
        request.setTitle("Introduction");
        request.setContentType(Lesson.ContentType.VIDEO);
        request.setContentUrl("https://cdn.example.com/intro.mp4");
        request.setDurationMinutes(12);
        request.setOrderIndex(0);
        request.setDescription("Course intro");
        request.setIsPreview(true);

        when(lessonService.addLesson(any(CreateLessonRequest.class))).thenReturn(lessonResponse());

        mockMvc.perform(post("/v1/lessons")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.lessonId").value(1))
                .andExpect(jsonPath("$.title").value("Introduction"))
                .andExpect(jsonPath("$.courseId").value(10));
    }

    @Test
    void addLessonShouldReturnBadRequestForInvalidPayload() throws Exception {
        CreateLessonRequest request = new CreateLessonRequest();
        request.setTitle("");

        mockMvc.perform(post("/v1/lessons")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").exists());

        verify(lessonService, never()).addLesson(any(CreateLessonRequest.class));
    }

    @Test
    void getLessonsByCourseShouldReturnLessons() throws Exception {
        when(lessonService.getLessonsByCourse(10)).thenReturn(List.of(lessonResponse()));

        mockMvc.perform(get("/v1/lessons/course/10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].lessonId").value(1))
                .andExpect(jsonPath("$[0].title").value("Introduction"));
    }

    @Test
    void getLessonByIdShouldReturnNotFoundWhenMissing() throws Exception {
        when(lessonService.getLessonById(99)).thenThrow(new RuntimeException("Lesson not found: 99"));

        mockMvc.perform(get("/v1/lessons/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Lesson not found: 99"));
    }

    @Test
    void getLessonByIdShouldReturnLesson() throws Exception {
        when(lessonService.getLessonById(1)).thenReturn(lessonResponse());

        mockMvc.perform(get("/v1/lessons/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lessonId").value(1))
                .andExpect(jsonPath("$.title").value("Introduction"));
    }

    @Test
    void getPreviewLessonsShouldReturnPreviewList() throws Exception {
        when(lessonService.getPreviewLessons(10)).thenReturn(List.of(lessonResponse()));

        mockMvc.perform(get("/v1/lessons/preview/10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].lessonId").value(1));
    }

    @Test
    void updateLessonShouldReturnUpdatedLesson() throws Exception {
        UpdateLessonRequest request = new UpdateLessonRequest();
        request.setTitle("Updated Lesson");
        request.setDurationMinutes(25);

        LessonResponse response = lessonResponse();
        response.setTitle("Updated Lesson");
        response.setDurationMinutes(25);

        when(lessonService.updateLesson(eq(1), any(UpdateLessonRequest.class))).thenReturn(response);

        mockMvc.perform(put("/v1/lessons/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Updated Lesson"))
                .andExpect(jsonPath("$.durationMinutes").value(25));
    }

    @Test
    void reorderLessonsShouldReturnUpdatedOrder() throws Exception {
        when(lessonService.reorderLessons(10, List.of(2, 1))).thenReturn(List.of(lessonResponse()));

        mockMvc.perform(put("/v1/lessons/reorder/10")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(List.of(2, 1))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].lessonId").value(1));
    }

    @Test
    void addResourceShouldReturnCreatedResponse() throws Exception {
        AddResourceRequest request = new AddResourceRequest();
        request.setName("Slides");
        request.setFileUrl("https://cdn.example.com/slides.pdf");
        request.setFileType("PDF");
        request.setSizeKb(256L);

        when(lessonService.addResource(eq(1), any(AddResourceRequest.class))).thenReturn(resourceResponse());

        mockMvc.perform(post("/v1/lessons/1/resources")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.resourceId").value(5))
                .andExpect(jsonPath("$.name").value("Slides"));
    }

    @Test
    void addResourceShouldReturnBadRequestForInvalidPayload() throws Exception {
        AddResourceRequest request = new AddResourceRequest();
        request.setName("");

        mockMvc.perform(post("/v1/lessons/1/resources")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").exists());

        verify(lessonService, never()).addResource(eq(1), any(AddResourceRequest.class));
    }

    @Test
    void deleteLessonShouldReturnSuccessMessage() throws Exception {
        mockMvc.perform(delete("/v1/lessons/1"))
                .andExpect(status().isOk())
                .andExpect(content().string("Lesson deleted successfully"));

        verify(lessonService).deleteLesson(1);
    }

    @Test
    void removeResourceShouldReturnNotFoundWhenMissing() throws Exception {
        doThrow(new RuntimeException("Resource not found: 11"))
                .when(lessonService).removeResource(11);

        mockMvc.perform(delete("/v1/lessons/resources/11"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Resource not found: 11"));
    }

    @Test
    void removeResourceShouldReturnSuccessMessage() throws Exception {
        mockMvc.perform(delete("/v1/lessons/resources/5"))
                .andExpect(status().isOk())
                .andExpect(content().string("Resource removed successfully"));

        verify(lessonService).removeResource(5);
    }

    @Test
    void countLessonsShouldReturnCount() throws Exception {
        when(lessonService.countLessonsByCourse(10)).thenReturn(4);

        mockMvc.perform(get("/v1/lessons/count/10"))
                .andExpect(status().isOk())
                .andExpect(content().string("4"));
    }

    private LessonResponse lessonResponse() {
        return LessonResponse.builder()
                .lessonId(1)
                .courseId(10)
                .title("Introduction")
                .contentType(Lesson.ContentType.VIDEO)
                .contentUrl("https://cdn.example.com/intro.mp4")
                .durationMinutes(12)
                .orderIndex(0)
                .description("Course intro")
                .isPreview(true)
                .resources(List.of())
                .build();
    }

    private ResourceResponse resourceResponse() {
        return ResourceResponse.builder()
                .resourceId(5)
                .lessonId(1)
                .name("Slides")
                .fileUrl("https://cdn.example.com/slides.pdf")
                .fileType("PDF")
                .sizeKb(256L)
                .build();
    }
}
