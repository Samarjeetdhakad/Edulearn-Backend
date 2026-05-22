package com.edulearn.progress.resource;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import com.edulearn.progress.config.GlobalExceptionHandler;
import com.edulearn.progress.dto.CertificateResponse;
import com.edulearn.progress.dto.ProgressResponse;
import com.edulearn.progress.dto.TrackProgressRequest;
import com.edulearn.progress.service.ProgressService;
import com.fasterxml.jackson.databind.ObjectMapper;

class ProgressResourceTest {

    private final ProgressService progressService = Mockito.mock(ProgressService.class);
    private final ObjectMapper objectMapper = new ObjectMapper();

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();
        mockMvc = MockMvcBuilders.standaloneSetup(new ProgressResource(progressService))
            .setControllerAdvice(new GlobalExceptionHandler())
            .setValidator(validator)
            .build();
    }

    @Test
    void trackProgressReturnsCreatedResponse() throws Exception {
        TrackProgressRequest request = request();
        when(progressService.trackProgress(any(TrackProgressRequest.class))).thenReturn(progressResponse());

        mockMvc.perform(post("/v1/progress/track")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.progressId").value(1));
    }

    @Test
    void trackProgressRejectsInvalidPayload() throws Exception {
        TrackProgressRequest request = new TrackProgressRequest();

        mockMvc.perform(post("/v1/progress/track")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.message").exists());
    }

    @Test
    void markCompleteReturnsUpdatedProgress() throws Exception {
        when(progressService.markLessonComplete(4, 7, 11)).thenReturn(progressResponse());

        mockMvc.perform(put("/v1/progress/complete/4/7/11"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.progressId").value(1));
    }

    @Test
    void getCourseProgressReturnsPercentageMap() throws Exception {
        when(progressService.getCourseProgress(4, 7)).thenReturn(50);

        mockMvc.perform(get("/v1/progress/course").param("studentId", "4").param("courseId", "7"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.progressPercent").value(50));
    }

    @Test
    void getLessonProgressAndAllProgressReturnServiceData() throws Exception {
        when(progressService.getLessonProgress(4, 11)).thenReturn(progressResponse());
        when(progressService.getAllProgressByStudent(4)).thenReturn(List.of(progressResponse()));

        mockMvc.perform(get("/v1/progress/lesson").param("studentId", "4").param("lessonId", "11"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.progressId").value(1));

        mockMvc.perform(get("/v1/progress/student/4"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].progressId").value(1));
    }

    @Test
    void certificateEndpointsReturnServiceData() throws Exception {
        when(progressService.issueCertificate(4, 7, "Course", "Teacher")).thenReturn(certificateResponse());
        when(progressService.getCertificate(4, 7)).thenReturn(certificateResponse());
        when(progressService.verifyCertificate("code-1")).thenReturn(certificateResponse());

        mockMvc.perform(post("/v1/certificates/issue")
                .param("studentId", "4")
                .param("courseId", "7")
                .param("courseName", "Course")
                .param("instructorName", "Teacher"))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.certificateId").value(9));

        mockMvc.perform(get("/v1/certificates").param("studentId", "4").param("courseId", "7"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.certificateId").value(9));

        mockMvc.perform(get("/v1/certificates/verify/code-1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.verificationCode").value("code-1"));
    }

    private TrackProgressRequest request() {
        TrackProgressRequest request = new TrackProgressRequest();
        request.setStudentId(4);
        request.setCourseId(7);
        request.setLessonId(11);
        request.setWatchedSeconds(320);
        return request;
    }

    private ProgressResponse progressResponse() {
        return ProgressResponse.builder()
            .progressId(1)
            .studentId(4)
            .courseId(7)
            .lessonId(11)
            .watchedSeconds(320)
            .isCompleted(true)
            .build();
    }

    private CertificateResponse certificateResponse() {
        return CertificateResponse.builder()
            .certificateId(9)
            .studentId(4)
            .courseId(7)
            .issuedAt(LocalDate.now())
            .certificateUrl("/certificates/download/code-1")
            .verificationCode("code-1")
            .courseName("Course")
            .instructorName("Teacher")
            .build();
    }
}
