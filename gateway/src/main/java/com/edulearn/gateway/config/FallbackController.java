package com.edulearn.gateway.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ServerWebExchange;

import java.time.LocalDateTime;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/fallback")
public class FallbackController {

    @RequestMapping("/auth")
    public ResponseEntity<Map<String, Object>> authFallback(ServerWebExchange exchange) {
        return serviceUnavailable("auth-service", "Authentication service is temporarily unavailable.");
    }

    @RequestMapping("/course")
    public ResponseEntity<Map<String, Object>> courseFallback(ServerWebExchange exchange) {
        return serviceUnavailable("course-service", "Course catalog is temporarily unavailable.");
    }

    @RequestMapping("/lesson")
    public ResponseEntity<Map<String, Object>> lessonFallback(ServerWebExchange exchange) {
        return serviceUnavailable("lesson-service", "Lesson content is temporarily unavailable.");
    }

    @RequestMapping("/enrollment")
    public ResponseEntity<Map<String, Object>> enrollmentFallback(ServerWebExchange exchange) {
        return serviceUnavailable("enrollment-service", "Enrollment service is temporarily unavailable.");
    }

    @RequestMapping("/assessment")
    public ResponseEntity<Map<String, Object>> assessmentFallback(ServerWebExchange exchange) {
        return serviceUnavailable("assessment-service", "Assessment service is temporarily unavailable.");
    }

    @RequestMapping("/payment")
    public ResponseEntity<Map<String, Object>> paymentFallback(ServerWebExchange exchange) {
        return serviceUnavailable("payment-service", "Payment service is temporarily unavailable. Your payment was NOT processed.");
    }

    @RequestMapping("/progress")
    public ResponseEntity<Map<String, Object>> progressFallback(ServerWebExchange exchange) {
        return serviceUnavailable("progress-service", "Progress tracking is temporarily unavailable.");
    }

    @RequestMapping("/discussion")
    public ResponseEntity<Map<String, Object>> discussionFallback(ServerWebExchange exchange) {
        return serviceUnavailable("discussion-service", "Discussion forums are temporarily unavailable.");
    }

    @RequestMapping("/notification")
    public ResponseEntity<Map<String, Object>> notificationFallback(ServerWebExchange exchange) {
        return serviceUnavailable("notification-service", "Notification service is temporarily unavailable.");
    }

    @RequestMapping("/web")
    public ResponseEntity<Map<String, Object>> webFallback(ServerWebExchange exchange) {
        return serviceUnavailable("edulearn-web", "The EduLearn website is temporarily unavailable.");
    }

    private ResponseEntity<Map<String, Object>> serviceUnavailable(String service, String message) {
        return ResponseEntity
            .status(HttpStatus.SERVICE_UNAVAILABLE)
            .body(Map.of(
                "error",     "Service Unavailable",
                "service",   service,
                "message",   message,
                "timestamp", LocalDateTime.now().toString(),
                "status",    503
            ));
    }
}