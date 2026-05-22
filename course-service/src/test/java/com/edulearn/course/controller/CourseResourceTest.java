package com.edulearn.course.controller;

import com.edulearn.course.dto.CourseResponse;
import com.edulearn.course.dto.CreateCourseRequest;
import com.edulearn.course.dto.UpdateCourseRequest;
import com.edulearn.course.entity.Course;
import com.edulearn.course.exception.GlobalExceptionHandler;
import com.edulearn.course.service.CourseService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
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

@ExtendWith(MockitoExtension.class)
class CourseResourceTest {

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @Mock
    private CourseService courseService;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        mockMvc = MockMvcBuilders
                .standaloneSetup(new CourseResource(courseService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void createCourseShouldReturnCreatedResponse() throws Exception {
        CreateCourseRequest request = new CreateCourseRequest();
        request.setTitle("Spring Boot Masterclass");
        request.setDescription("Build production APIs");
        request.setCategory("Backend");
        request.setLevel(Course.Level.INTERMEDIATE);
        request.setPrice(499.0);
        request.setLanguage("English");

        CourseResponse response = courseResponse();

        when(courseService.createCourse(any(CreateCourseRequest.class), eq(42))).thenReturn(response);

        mockMvc.perform(post("/v1/courses")
                        .header("X-Auth-User-Id", "42")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.courseId").value(1))
                .andExpect(jsonPath("$.title").value("Spring Boot Masterclass"))
                .andExpect(jsonPath("$.instructorId").value(42));
    }

    @Test
    void createCourseShouldReturnBadRequestForInvalidPayload() throws Exception {
        CreateCourseRequest request = new CreateCourseRequest();
        request.setTitle("");
        request.setCategory("");
        request.setPrice(-1.0);

        mockMvc.perform(post("/v1/courses")
                        .header("X-Auth-User-Id", "42")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.details.title").value("Title is required"))
                .andExpect(jsonPath("$.details.category").value("Category is required"))
                .andExpect(jsonPath("$.details.level").value("Level is required"))
                .andExpect(jsonPath("$.details.price").value("Price cannot be negative"));

        verify(courseService, never()).createCourse(any(CreateCourseRequest.class), any());
    }

    @Test
    void createCourseShouldReturnBadRequestWhenHeaderIsNotNumeric() throws Exception {
        CreateCourseRequest request = new CreateCourseRequest();
        request.setTitle("Spring Boot Masterclass");
        request.setCategory("Backend");
        request.setLevel(Course.Level.BEGINNER);
        request.setPrice(0.0);

        mockMvc.perform(post("/v1/courses")
                        .header("X-Auth-User-Id", "abc")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        verify(courseService, never()).createCourse(any(CreateCourseRequest.class), any());
    }

    @Test
    void getAllCoursesShouldReturnCourses() throws Exception {
        when(courseService.getAllCourses()).thenReturn(List.of(courseResponse()));

        mockMvc.perform(get("/v1/courses"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Spring Boot Masterclass"));
    }

    @Test
    void getCourseByIdShouldReturnCourse() throws Exception {
        when(courseService.getCourseById(1)).thenReturn(courseResponse());

        mockMvc.perform(get("/v1/courses/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.courseId").value(1))
                .andExpect(jsonPath("$.category").value("Backend"));
    }

    @Test
    void getFeaturedCoursesShouldReturnCourses() throws Exception {
        when(courseService.getFeaturedCourses()).thenReturn(List.of(courseResponse()));

        mockMvc.perform(get("/v1/courses/featured"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].courseId").value(1));
    }

    @Test
    void searchCoursesShouldReturnResults() throws Exception {
        when(courseService.searchCourses("Spring")).thenReturn(List.of(courseResponse()));

        mockMvc.perform(get("/v1/courses/search").param("keyword", "Spring"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Spring Boot Masterclass"));
    }

    @Test
    void getCoursesByCategoryShouldReturnResults() throws Exception {
        when(courseService.getCoursesByCategory("Backend")).thenReturn(List.of(courseResponse()));

        mockMvc.perform(get("/v1/courses/category/Backend"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].category").value("Backend"));
    }

    @Test
    void getCoursesByInstructorShouldReturnResults() throws Exception {
        when(courseService.getCoursesByInstructor(42)).thenReturn(List.of(courseResponse()));

        mockMvc.perform(get("/v1/courses/instructor/42"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].instructorId").value(42));
    }

    @Test
    void getCoursesByLevelShouldReturnResults() throws Exception {
        when(courseService.getCoursesByLevel("BEGINNER")).thenReturn(List.of(courseResponse()));

        mockMvc.perform(get("/v1/courses/level/BEGINNER"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].level").value("INTERMEDIATE"));
    }

    @Test
    void getCoursesByLanguageShouldReturnResults() throws Exception {
        when(courseService.getCoursesByLanguage("English")).thenReturn(List.of(courseResponse()));

        mockMvc.perform(get("/v1/courses/language/English"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].language").value("English"));
    }

    @Test
    void getCoursesByMaxPriceShouldReturnResults() throws Exception {
        when(courseService.getCoursesByMaxPrice(500.0)).thenReturn(List.of(courseResponse()));

        mockMvc.perform(get("/v1/courses/price").param("max", "500"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].price").value(499.0));
    }

    @Test
    void updateCourseShouldReturnUpdatedCourse() throws Exception {
        UpdateCourseRequest request = new UpdateCourseRequest();
        request.setTitle("Updated Course");
        request.setPrice(599.0);

        CourseResponse response = courseResponse();
        response.setTitle("Updated Course");
        response.setPrice(599.0);

        when(courseService.updateCourse(eq(1), any(UpdateCourseRequest.class))).thenReturn(response);

        mockMvc.perform(put("/v1/courses/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Updated Course"))
                .andExpect(jsonPath("$.price").value(599.0));
    }

    @Test
    void publishCourseShouldReturnSuccessMessage() throws Exception {
        mockMvc.perform(put("/v1/courses/1/publish"))
                .andExpect(status().isOk())
                .andExpect(content().string("Course published successfully"));

        verify(courseService).publishCourse(1);
    }

    @Test
    void unpublishCourseShouldReturnSuccessMessage() throws Exception {
        mockMvc.perform(put("/v1/courses/1/unpublish"))
                .andExpect(status().isOk())
                .andExpect(content().string("Course unpublished successfully"));

        verify(courseService).unpublishCourse(1);
    }

    @Test
    void approveCourseShouldReturnSuccessMessage() throws Exception {
        mockMvc.perform(put("/v1/courses/1/approve"))
                .andExpect(status().isOk())
                .andExpect(content().string("Course approved successfully"));

        verify(courseService).approveCourse(1);
    }

    @Test
    void rejectCourseShouldReturnSuccessMessage() throws Exception {
        mockMvc.perform(put("/v1/courses/1/reject"))
                .andExpect(status().isOk())
                .andExpect(content().string("Course rejected successfully"));

        verify(courseService).rejectCourse(1);
    }

    @Test
    void deleteCourseShouldReturnSuccessMessage() throws Exception {
        mockMvc.perform(delete("/v1/courses/1"))
                .andExpect(status().isOk())
                .andExpect(content().string("Course deleted successfully"));

        verify(courseService).deleteCourse(1);
    }

    @Test
    void deleteCourseShouldReturnNotFoundWhenServiceThrows() throws Exception {
        doThrow(new RuntimeException("Course not found: 88"))
                .when(courseService).deleteCourse(88);

        mockMvc.perform(delete("/v1/courses/88"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Course not found: 88"));
    }

    private CourseResponse courseResponse() {
        return CourseResponse.builder()
                .courseId(1)
                .title("Spring Boot Masterclass")
                .description("Build production APIs")
                .category("Backend")
                .level(Course.Level.INTERMEDIATE)
                .price(499.0)
                .instructorId(42)
                .thumbnailUrl("https://cdn.example.com/course.png")
                .totalDuration(180)
                .isPublished(true)
                .language("English")
                .approvalStatus(Course.ApprovalStatus.APPROVED)
                .rating(4.8)
                .totalEnrollments(120)
                .build();
    }
}
