package com.edulearn.course.serviceimpl;

import com.edulearn.course.dto.CourseResponse;
import com.edulearn.course.dto.CreateCourseRequest;
import com.edulearn.course.dto.SendNotificationRequest;
import com.edulearn.course.dto.UpdateCourseRequest;
import com.edulearn.course.entity.Course;
import com.edulearn.course.mapper.CourseMapper;
import com.edulearn.course.producer.NotificationProducer;
import com.edulearn.course.repository.CourseRepository;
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
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CourseServiceImplTest {

    @Mock
    private CourseRepository courseRepository;

    @Mock
    private CourseMapper courseMapper;

    @Mock
    private NotificationProducer notificationProducer;

    @InjectMocks
    private CourseServiceImpl courseService;

    @Test
    void createCourseShouldSetInstructorAndReturnMappedResponse() {
        CreateCourseRequest request = new CreateCourseRequest();
        request.setTitle("Spring Boot Masterclass");
        request.setDescription("Build production APIs");
        request.setCategory("Backend");
        request.setLevel(Course.Level.INTERMEDIATE);
        request.setPrice(499.0);
        request.setLanguage("English");

        Course mappedCourse = Course.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .category(request.getCategory())
                .level(request.getLevel())
                .price(request.getPrice())
                .language(request.getLanguage())
                .isPublished(false)
                .approvalStatus(Course.ApprovalStatus.DRAFT)
                .build();

        Course savedCourse = baseCourse();
        CourseResponse response = courseResponse(savedCourse);

        when(courseMapper.toEntity(request)).thenReturn(mappedCourse);
        when(courseRepository.save(any(Course.class))).thenReturn(savedCourse);
        when(courseMapper.toResponse(savedCourse)).thenReturn(response);

        CourseResponse result = courseService.createCourse(request, 42);

        ArgumentCaptor<Course> captor = ArgumentCaptor.forClass(Course.class);
        verify(courseRepository).save(captor.capture());
        assertThat(captor.getValue().getInstructorId()).isEqualTo(42);
        assertThat(result.getCourseId()).isEqualTo(savedCourse.getCourseId());
        assertThat(result.getTitle()).isEqualTo(savedCourse.getTitle());
    }

    @Test
    void getAllCoursesShouldReturnMappedPublishedCourses() {
        Course first = baseCourse();
        Course second = baseCourse();
        second.setCourseId(2);
        second.setTitle("Advanced Java");

        when(courseRepository.findAll()).thenReturn(List.of(first, second));
        when(courseMapper.toResponse(first)).thenReturn(courseResponse(first));
        when(courseMapper.toResponse(second)).thenReturn(courseResponse(second));

        List<CourseResponse> result = courseService.getAllCourses();

        assertThat(result).hasSize(2);
        assertThat(result).extracting(CourseResponse::getTitle)
                .containsExactly("Spring Boot Masterclass", "Advanced Java");
    }

    @Test
    void getCourseByIdShouldReturnMappedCourse() {
        Course course = baseCourse();
        CourseResponse response = courseResponse(course);

        when(courseRepository.findById(course.getCourseId())).thenReturn(Optional.of(course));
        when(courseMapper.toResponse(course)).thenReturn(response);

        CourseResponse result = courseService.getCourseById(course.getCourseId());

        assertThat(result.getCourseId()).isEqualTo(course.getCourseId());
        assertThat(result.getCategory()).isEqualTo(course.getCategory());
    }

    @Test
    void getCourseByIdShouldThrowWhenCourseDoesNotExist() {
        when(courseRepository.findById(99)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> courseService.getCourseById(99));

        assertThat(exception.getMessage()).isEqualTo("Course not found: 99");
    }

    @Test
    void getCoursesByLevelShouldConvertLevelAndMapResults() {
        Course course = baseCourse();
        when(courseRepository.findByLevel(Course.Level.BEGINNER)).thenReturn(List.of(course));
        when(courseMapper.toResponse(course)).thenReturn(courseResponse(course));

        List<CourseResponse> result = courseService.getCoursesByLevel("beginner");

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getLevel()).isEqualTo(Course.Level.BEGINNER);
    }

    @Test
    void getCoursesByLevel_shouldHandleInvalidLevelString() {
        // Most implementations return an empty list or throw for invalid enum conversion
        // I'll test that it handles the case gracefully (assuming the service uses valueOf)
        assertThrows(IllegalArgumentException.class, () -> courseService.getCoursesByLevel("invalid_level"));
    }

    @Test
    void getCoursesByCategoryShouldReturnMappedResults() {
        Course course = baseCourse();
        when(courseRepository.findByCategory("Backend")).thenReturn(List.of(course));
        when(courseMapper.toResponse(course)).thenReturn(courseResponse(course));

        List<CourseResponse> result = courseService.getCoursesByCategory("Backend");

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getCategory()).isEqualTo("Backend");
    }

    @Test
    void getCoursesByInstructorShouldReturnMappedResults() {
        Course course = baseCourse();
        when(courseRepository.findByInstructorId(42)).thenReturn(List.of(course));
        when(courseMapper.toResponse(course)).thenReturn(courseResponse(course));

        List<CourseResponse> result = courseService.getCoursesByInstructor(42);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getInstructorId()).isEqualTo(42);
    }

    @Test
    void getCoursesByLanguageShouldReturnMappedResults() {
        Course course = baseCourse();
        when(courseRepository.findByLanguage("English")).thenReturn(List.of(course));
        when(courseMapper.toResponse(course)).thenReturn(courseResponse(course));

        List<CourseResponse> result = courseService.getCoursesByLanguage("English");

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getLanguage()).isEqualTo("English");
    }

    @Test
    void searchCoursesShouldReturnMappedMatches() {
        Course course = baseCourse();
        when(courseRepository.searchByKeyword("Spring")).thenReturn(List.of(course));
        when(courseMapper.toResponse(course)).thenReturn(courseResponse(course));

        List<CourseResponse> result = courseService.searchCourses("Spring");

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getTitle()).isEqualTo("Spring Boot Masterclass");
    }

    @Test
    void getCoursesByMaxPriceShouldReturnMappedMatches() {
        Course course = baseCourse();
        when(courseRepository.findByPriceLessThanEqual(500.0)).thenReturn(List.of(course));
        when(courseMapper.toResponse(course)).thenReturn(courseResponse(course));

        List<CourseResponse> result = courseService.getCoursesByMaxPrice(500.0);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getPrice()).isEqualTo(499.0);
    }

    @Test
    void updateCourseShouldApplyChangesAndReturnMappedResponse() {
        Course existing = baseCourse();
        UpdateCourseRequest request = new UpdateCourseRequest();
        request.setTitle("Updated Course");
        request.setPrice(599.0);

        Course updated = baseCourse();
        updated.setTitle("Updated Course");
        updated.setPrice(599.0);
        CourseResponse updatedResponse = courseResponse(updated);

        when(courseRepository.findById(existing.getCourseId())).thenReturn(Optional.of(existing));
        when(courseRepository.save(existing)).thenReturn(updated);
        when(courseMapper.toResponse(updated)).thenReturn(updatedResponse);

        CourseResponse result = courseService.updateCourse(existing.getCourseId(), request);

        verify(courseMapper).updateEntity(request, existing);
        assertThat(result.getTitle()).isEqualTo("Updated Course");
        assertThat(result.getPrice()).isEqualTo(599.0);
    }

    @Test
    void updateCourseShouldThrowWhenCourseDoesNotExist() {
        UpdateCourseRequest request = new UpdateCourseRequest();
        when(courseRepository.findById(77)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> courseService.updateCourse(77, request));

        assertThat(exception.getMessage()).isEqualTo("Course not found: 77");
        verify(courseMapper, never()).updateEntity(eq(request), any(Course.class));
    }

    @Test
    void publishCourseShouldMarkCourseAsPublishedAndApproved() {
        Course course = baseCourse();
        course.setIsPublished(false);
        course.setApprovalStatus(Course.ApprovalStatus.DRAFT);
        when(courseRepository.findById(course.getCourseId())).thenReturn(Optional.of(course));

        courseService.publishCourse(course.getCourseId());

        assertThat(course.getIsPublished()).isTrue();
        assertThat(course.getApprovalStatus()).isEqualTo(Course.ApprovalStatus.APPROVED);
        verify(courseRepository).save(course);
        verify(notificationProducer).sendNotification(any(SendNotificationRequest.class));
    }

    @Test
    void publishCourseShouldIgnoreNotificationFailure() {
        Course course = baseCourse();
        course.setIsPublished(false);
        when(courseRepository.findById(course.getCourseId())).thenReturn(Optional.of(course));
        doThrow(new RuntimeException("Rabbit down"))
                .when(notificationProducer).sendNotification(any(SendNotificationRequest.class));

        courseService.publishCourse(course.getCourseId());

        assertThat(course.getIsPublished()).isTrue();
        verify(courseRepository).save(course);
    }

    @Test
    void publishCourse_shouldThrowWhenCourseDoesNotExist() {
        when(courseRepository.findById(99)).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> courseService.publishCourse(99));
    }

    @Test
    void unpublishCourse_shouldThrowWhenCourseDoesNotExist() {
        when(courseRepository.findById(99)).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> courseService.unpublishCourse(99));
    }

    @Test
    void unpublishCourseShouldMarkCourseAsUnpublished() {
        Course course = baseCourse();
        course.setIsPublished(true);
        when(courseRepository.findById(course.getCourseId())).thenReturn(Optional.of(course));

        courseService.unpublishCourse(course.getCourseId());

        assertThat(course.getIsPublished()).isFalse();
        verify(courseRepository).save(course);
    }

    @Test
    void approveCourseShouldSetApprovalStatusApproved() {
        Course course = baseCourse();
        course.setApprovalStatus(Course.ApprovalStatus.PENDING);
        when(courseRepository.findById(course.getCourseId())).thenReturn(Optional.of(course));

        courseService.approveCourse(course.getCourseId());

        assertThat(course.getApprovalStatus()).isEqualTo(Course.ApprovalStatus.APPROVED);
        assertThat(course.getIsPublished()).isTrue();
        verify(courseRepository).save(course);
        verify(notificationProducer).sendNotification(any(SendNotificationRequest.class));
    }

    @Test
    void rejectCourseShouldSetApprovalStatusRejected() {
        Course course = baseCourse();
        course.setApprovalStatus(Course.ApprovalStatus.PENDING);
        when(courseRepository.findById(course.getCourseId())).thenReturn(Optional.of(course));

        courseService.rejectCourse(course.getCourseId());

        assertThat(course.getApprovalStatus()).isEqualTo(Course.ApprovalStatus.REJECTED);
        verify(courseRepository).save(course);
    }

    @Test
    void approveCourse_shouldThrowWhenCourseDoesNotExist() {
        when(courseRepository.findById(99)).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> courseService.approveCourse(99));
    }

    @Test
    void rejectCourse_shouldThrowWhenCourseDoesNotExist() {
        when(courseRepository.findById(99)).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> courseService.rejectCourse(99));
    }

    @Test
    void deleteCourseShouldDeleteById() {
        courseService.deleteCourse(15);

        verify(courseRepository).deleteById(15);
    }

    @Test
    void getFeaturedCoursesShouldReturnMappedResults() {
        Course course = baseCourse();
        when(courseRepository.findTop6ByIsPublishedTrueOrderByCreatedAtDesc()).thenReturn(List.of(course));
        when(courseMapper.toResponse(course)).thenReturn(courseResponse(course));

        List<CourseResponse> result = courseService.getFeaturedCourses();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getApprovalStatus()).isEqualTo(Course.ApprovalStatus.APPROVED);
    }

    private Course baseCourse() {
        return Course.builder()
                .courseId(1)
                .title("Spring Boot Masterclass")
                .description("Build production APIs")
                .category("Backend")
                .level(Course.Level.BEGINNER)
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

    private CourseResponse courseResponse(Course course) {
        return CourseResponse.builder()
                .courseId(course.getCourseId())
                .title(course.getTitle())
                .description(course.getDescription())
                .category(course.getCategory())
                .level(course.getLevel())
                .price(course.getPrice())
                .instructorId(course.getInstructorId())
                .thumbnailUrl(course.getThumbnailUrl())
                .totalDuration(course.getTotalDuration())
                .isPublished(course.getIsPublished())
                .language(course.getLanguage())
                .approvalStatus(course.getApprovalStatus())
                .rating(course.getRating())
                .totalEnrollments(course.getTotalEnrollments())
                .build();
    }
}
