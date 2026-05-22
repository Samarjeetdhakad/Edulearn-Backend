package com.edulearn.gateway.config;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Stream;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

class FallbackControllerTest {

    private final FallbackController controller = new FallbackController();

    @ParameterizedTest
    @MethodSource("fallbackResponses")
    void fallbackEndpointsReturnServiceUnavailableResponse(
        Function<FallbackController, ResponseEntity<Map<String, Object>>> invocation,
        String service,
        String message
    ) {
        ResponseEntity<Map<String, Object>> response = invocation.apply(controller);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.SERVICE_UNAVAILABLE);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().get("error")).isEqualTo("Service Unavailable");
        assertThat(response.getBody().get("service")).isEqualTo(service);
        assertThat(response.getBody().get("message")).isEqualTo(message);
        assertThat(response.getBody().get("status")).isEqualTo(503);
        assertThat(LocalDateTime.parse(response.getBody().get("timestamp").toString())).isNotNull();
    }

    private static Stream<Arguments> fallbackResponses() {
        return Stream.of(
            Arguments.of((Function<FallbackController, ResponseEntity<Map<String, Object>>>) controller -> controller.authFallback(null),
                "auth-service", "Authentication service is temporarily unavailable."),
            Arguments.of((Function<FallbackController, ResponseEntity<Map<String, Object>>>) controller -> controller.courseFallback(null),
                "course-service", "Course catalog is temporarily unavailable."),
            Arguments.of((Function<FallbackController, ResponseEntity<Map<String, Object>>>) controller -> controller.lessonFallback(null),
                "lesson-service", "Lesson content is temporarily unavailable."),
            Arguments.of((Function<FallbackController, ResponseEntity<Map<String, Object>>>) controller -> controller.enrollmentFallback(null),
                "enrollment-service", "Enrollment service is temporarily unavailable."),
            Arguments.of((Function<FallbackController, ResponseEntity<Map<String, Object>>>) controller -> controller.assessmentFallback(null),
                "assessment-service", "Assessment service is temporarily unavailable."),
            Arguments.of((Function<FallbackController, ResponseEntity<Map<String, Object>>>) controller -> controller.paymentFallback(null),
                "payment-service", "Payment service is temporarily unavailable. Your payment was NOT processed."),
            Arguments.of((Function<FallbackController, ResponseEntity<Map<String, Object>>>) controller -> controller.progressFallback(null),
                "progress-service", "Progress tracking is temporarily unavailable."),
            Arguments.of((Function<FallbackController, ResponseEntity<Map<String, Object>>>) controller -> controller.discussionFallback(null),
                "discussion-service", "Discussion forums are temporarily unavailable."),
            Arguments.of((Function<FallbackController, ResponseEntity<Map<String, Object>>>) controller -> controller.notificationFallback(null),
                "notification-service", "Notification service is temporarily unavailable."),
            Arguments.of((Function<FallbackController, ResponseEntity<Map<String, Object>>>) controller -> controller.webFallback(null),
                "edulearn-web", "The EduLearn website is temporarily unavailable.")
        );
    }
}
