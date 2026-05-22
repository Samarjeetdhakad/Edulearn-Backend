package com.edulearn.course.mapper;

import com.edulearn.course.dto.CourseResponse;
import com.edulearn.course.dto.CreateCourseRequest;
import com.edulearn.course.dto.UpdateCourseRequest;
import com.edulearn.course.entity.Course;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class CourseMapperTest {

    private CourseMapper courseMapper;

    @BeforeEach
    void setUp() {
        courseMapper = new CourseMapper();
    }

    @Test
    void toEntityShouldMapRequestAndApplyDefaults() {
        CreateCourseRequest request = new CreateCourseRequest();
        request.setTitle("Spring Boot");
        request.setDescription("API course");
        request.setCategory("Backend");
        request.setLevel(Course.Level.INTERMEDIATE);
        request.setPrice(null);
        request.setInstructorName("Jane Doe");
        request.setThumbnailUrl("https://cdn.example.com/course.png");
        request.setLanguage(null);

        Course course = courseMapper.toEntity(request);

        assertThat(course.getTitle()).isEqualTo("Spring Boot");
        assertThat(course.getDescription()).isEqualTo("API course");
        assertThat(course.getCategory()).isEqualTo("Backend");
        assertThat(course.getLevel()).isEqualTo(Course.Level.INTERMEDIATE);
        assertThat(course.getPrice()).isEqualTo(0.0);
        assertThat(course.getInstructorName()).isEqualTo("Jane Doe");
        assertThat(course.getThumbnailUrl()).isEqualTo("https://cdn.example.com/course.png");
        assertThat(course.getLanguage()).isEqualTo("English");
        assertThat(course.getIsPublished()).isFalse();
        assertThat(course.getApprovalStatus()).isEqualTo(Course.ApprovalStatus.DRAFT);
        assertThat(course.getTotalDuration()).isEqualTo(0);
        assertThat(course.getRating()).isEqualTo(0.0);
        assertThat(course.getTotalEnrollments()).isEqualTo(0);
    }

    @Test
    void toResponseShouldReturnNullWhenCourseIsNull() {
        assertThat(courseMapper.toResponse(null)).isNull();
    }

    @Test
    void toResponseShouldMapEntityFields() {
        Course course = Course.builder()
                .courseId(1)
                .title("Spring Boot")
                .description("API course")
                .category("Backend")
                .level(Course.Level.BEGINNER)
                .price(499.0)
                .instructorId(42)
                .instructorName("Jane Doe")
                .thumbnailUrl("https://cdn.example.com/course.png")
                .totalDuration(180)
                .isPublished(true)
                .language("English")
                .approvalStatus(Course.ApprovalStatus.APPROVED)
                .rating(4.8)
                .totalEnrollments(150)
                .createdAt(LocalDateTime.of(2026, 5, 11, 15, 0))
                .updatedAt(LocalDateTime.of(2026, 5, 11, 15, 30))
                .build();

        CourseResponse response = courseMapper.toResponse(course);

        assertThat(response.getCourseId()).isEqualTo(1);
        assertThat(response.getInstructorId()).isEqualTo(42);
        assertThat(response.getApprovalStatus()).isEqualTo(Course.ApprovalStatus.APPROVED);
        assertThat(response.getCreatedAt()).isEqualTo(course.getCreatedAt());
        assertThat(response.getUpdatedAt()).isEqualTo(course.getUpdatedAt());
    }

    @Test
    void updateEntityShouldOnlyApplyProvidedFields() {
        Course course = Course.builder()
                .title("Old")
                .description("Old description")
                .category("Backend")
                .level(Course.Level.BEGINNER)
                .price(100.0)
                .instructorName("John Doe")
                .thumbnailUrl("old.png")
                .language("English")
                .build();

        UpdateCourseRequest request = new UpdateCourseRequest();
        request.setTitle("New");
        request.setPrice(200.0);
        request.setLanguage("Hindi");

        courseMapper.updateEntity(request, course);

        assertThat(course.getTitle()).isEqualTo("New");
        assertThat(course.getPrice()).isEqualTo(200.0);
        assertThat(course.getLanguage()).isEqualTo("Hindi");
        assertThat(course.getDescription()).isEqualTo("Old description");
        assertThat(course.getInstructorName()).isEqualTo("John Doe");
    }

    @Test
    void toEntity_shouldMapProvidedPriceAndLanguage() {
        CreateCourseRequest request = new CreateCourseRequest();
        request.setPrice(199.0);
        request.setLanguage("Hindi");

        Course course = courseMapper.toEntity(request);

        assertThat(course.getPrice()).isEqualTo(199.0);
        assertThat(course.getLanguage()).isEqualTo("Hindi");
    }

    @Test
    void toResponse_shouldReturnDefaultPublishedStatusWhenNull() {
        Course course = Course.builder()
                .isPublished(null) // NULL PUBLISHED STATUS
                .build();

        CourseResponse response = courseMapper.toResponse(course);

        assertThat(response.getIsPublished()).isFalse();
    }

    @Test
    void updateEntity_shouldNotModifyFieldsWhenRequestValuesAreNull() {
        Course course = Course.builder()
                .title("Original Title")
                .description("Original Description")
                .category("Original Category")
                .level(Course.Level.BEGINNER)
                .price(100.0)
                .instructorName("Original Instructor")
                .thumbnailUrl("original.png")
                .language("English")
                .build();

        UpdateCourseRequest request = new UpdateCourseRequest();
        // ALL FIELDS NULL

        courseMapper.updateEntity(request, course);

        assertThat(course.getTitle()).isEqualTo("Original Title");
        assertThat(course.getDescription()).isEqualTo("Original Description");
        assertThat(course.getCategory()).isEqualTo("Original Category");
        assertThat(course.getLevel()).isEqualTo(Course.Level.BEGINNER);
        assertThat(course.getPrice()).isEqualTo(100.0);
        assertThat(course.getInstructorName()).isEqualTo("Original Instructor");
        assertThat(course.getThumbnailUrl()).isEqualTo("original.png");
        assertThat(course.getLanguage()).isEqualTo("English");
    }
    @Test
    void updateEntity_shouldUpdateAllFieldsWhenRequestValuesAreProvided() {
        Course course = new Course();
        UpdateCourseRequest request = new UpdateCourseRequest();
        request.setTitle("New Title");
        request.setDescription("New Description");
        request.setCategory("New Category");
        request.setLevel(Course.Level.ADVANCED);
        request.setPrice(500.0);
        request.setInstructorName("New Instructor");
        request.setThumbnailUrl("new.png");
        request.setLanguage("Spanish");

        courseMapper.updateEntity(request, course);

        assertThat(course.getTitle()).isEqualTo("New Title");
        assertThat(course.getDescription()).isEqualTo("New Description");
        assertThat(course.getCategory()).isEqualTo("New Category");
        assertThat(course.getLevel()).isEqualTo(Course.Level.ADVANCED);
        assertThat(course.getPrice()).isEqualTo(500.0);
        assertThat(course.getInstructorName()).isEqualTo("New Instructor");
        assertThat(course.getThumbnailUrl()).isEqualTo("new.png");
        assertThat(course.getLanguage()).isEqualTo("Spanish");
    }
}
