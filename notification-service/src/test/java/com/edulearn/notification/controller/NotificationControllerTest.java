package com.edulearn.notification.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import com.edulearn.notification.dto.EmailRequest;
import com.edulearn.notification.dto.NotificationResponse;
import com.edulearn.notification.dto.SendBulkNotificationRequest;
import com.edulearn.notification.dto.SendNotificationRequest;
import com.edulearn.notification.exception.GlobalExceptionHandler;
import com.edulearn.notification.service.NotificationService;
import com.fasterxml.jackson.databind.ObjectMapper;

class NotificationControllerTest {

    private final NotificationService notificationService = Mockito.mock(NotificationService.class);
    private final ObjectMapper objectMapper = new ObjectMapper();

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();
        mockMvc = MockMvcBuilders.standaloneSetup(new NotificationController(notificationService))
            .setControllerAdvice(new GlobalExceptionHandler())
            .setValidator(validator)
            .build();
    }

    @Test
    void sendReturnsCreatedMessage() throws Exception {
        SendNotificationRequest request = SendNotificationRequest.builder()
            .userId(1).type("PAYMENT").title("Paid").message("Success").build();

        mockMvc.perform(post("/v1/notifications/send")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.message").value("Notification sent successfully"));

        verify(notificationService).sendNotification(any(SendNotificationRequest.class));
    }

    @Test
    void sendRejectsInvalidPayload() throws Exception {
        SendNotificationRequest request = SendNotificationRequest.builder().title("").message("").build();

        mockMvc.perform(post("/v1/notifications/send")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.message").exists());
    }

    @Test
    void sendBulkReturnsCreatedMessage() throws Exception {
        SendBulkNotificationRequest request = SendBulkNotificationRequest.builder()
            .userIds(List.of(1, 2)).type("APPROVAL").title("Review").message("Please review").build();

        mockMvc.perform(post("/v1/notifications/send-bulk")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.message").value("Bulk notifications sent successfully"));
    }

    @Test
    void sendEmailReturnsOkMessage() throws Exception {
        EmailRequest request = new EmailRequest();
        request.setToEmail("learner@example.com");
        request.setSubject("Hello");
        request.setBody("Welcome");

        mockMvc.perform(post("/v1/notifications/send-email")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.message").value("Email sent successfully"));

        verify(notificationService).sendEmailAlert("learner@example.com", "Hello", "Welcome");
    }

    @Test
    void getByUserReturnsNotifications() throws Exception {
        when(notificationService.getByUser(5)).thenReturn(List.of(NotificationResponse.builder().notificationId(1).title("Saved").build()));

        mockMvc.perform(get("/v1/notifications/user/5"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].notificationId").value(1));
    }

    @Test
    void getAllReturnsNotifications() throws Exception {
        when(notificationService.getAll()).thenReturn(List.of(NotificationResponse.builder().notificationId(2).title("All").build()));

        mockMvc.perform(get("/v1/notifications/all"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].notificationId").value(2));
    }

    @Test
    void getUnreadCountReturnsMap() throws Exception {
        when(notificationService.getUnreadCount(5)).thenReturn(4);

        mockMvc.perform(get("/v1/notifications/user/5/unread-count"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.unreadCount").value(4));
    }

    @Test
    void markAsReadReturnsSuccessMessage() throws Exception {
        mockMvc.perform(put("/v1/notifications/8/read"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.message").value("Notification marked as read"));

        verify(notificationService).markAsRead(8);
    }

    @Test
    void markAllReadReturnsSuccessMessage() throws Exception {
        mockMvc.perform(put("/v1/notifications/user/3/read-all"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.message").value("All notifications marked as read"));

        verify(notificationService).markAllRead(3);
    }

    @Test
    void deleteReturnsSuccessMessage() throws Exception {
        mockMvc.perform(delete("/v1/notifications/12"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.message").value("Notification deleted successfully"));

        verify(notificationService).deleteNotification(12);
    }
}
