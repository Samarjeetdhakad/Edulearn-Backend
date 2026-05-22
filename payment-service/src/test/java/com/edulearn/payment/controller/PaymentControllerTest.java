package com.edulearn.payment.controller;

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
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import com.edulearn.payment.config.GlobalExceptionHandler;
import com.edulearn.payment.dto.CreateOrderRequest;
import com.edulearn.payment.dto.PaymentResponse;
import com.edulearn.payment.dto.SubscribeRequest;
import com.edulearn.payment.dto.SubscriptionResponse;
import com.edulearn.payment.dto.VerifyPaymentRequest;
import com.edulearn.payment.entity.Payment;
import com.edulearn.payment.entity.Subscription;
import com.edulearn.payment.service.PaymentService;
import com.fasterxml.jackson.databind.ObjectMapper;

class PaymentControllerTest {

    private final PaymentService paymentService = Mockito.mock(PaymentService.class);
    private final ObjectMapper objectMapper = new ObjectMapper();

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();
        mockMvc = MockMvcBuilders.standaloneSetup(new PaymentController(paymentService))
            .setControllerAdvice(new GlobalExceptionHandler())
            .setValidator(validator)
            .build();
    }

    @Test
    void getAllPaymentsReturnsList() throws Exception {
        when(paymentService.getAllPayments()).thenReturn(List.of(paymentResponse()));

        mockMvc.perform(get("/v1/payments/all"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].paymentId").value(1));
    }

    @Test
    void createOrderReturnsCreatedPayload() throws Exception {
        CreateOrderRequest request = new CreateOrderRequest();
        request.setStudentId(2);
        request.setCourseId(6);
        request.setAmount(499.0);
        request.setCurrency("INR");
        when(paymentService.createRazorpayOrder(any(CreateOrderRequest.class)))
            .thenReturn(Map.of("razorpayOrderId", "order_123", "amount", 49900));

        mockMvc.perform(post("/v1/payments/create-order")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.razorpayOrderId").value("order_123"));
    }

    @Test
    void createOrderRejectsInvalidPayload() throws Exception {
        CreateOrderRequest request = new CreateOrderRequest();
        request.setAmount(-1.0);

        mockMvc.perform(post("/v1/payments/create-order")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.message").exists());
    }

    @Test
    void verifyPaymentReturnsServiceResponse() throws Exception {
        VerifyPaymentRequest request = new VerifyPaymentRequest();
        request.setStudentId(2);
        request.setCourseId(6);
        request.setRazorpayOrderId("order_123");
        request.setRazorpayPaymentId("pay_123");
        request.setRazorpaySignature("sig");
        when(paymentService.verifyAndSavePayment(any(VerifyPaymentRequest.class))).thenReturn(paymentResponse());

        mockMvc.perform(post("/v1/payments/verify")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.paymentId").value(1));
    }

    @Test
    void refundPaymentReturnsServiceResponse() throws Exception {
        when(paymentService.refundPayment(1)).thenReturn(paymentResponse());

        mockMvc.perform(post("/v1/payments/1/refund"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.paymentId").value(1));
    }

    @Test
    void getByStudentReturnsPayments() throws Exception {
        when(paymentService.getPaymentsByStudent(2)).thenReturn(List.of(paymentResponse()));

        mockMvc.perform(get("/v1/payments/student/2"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].studentId").value(2));
    }

    @Test
    void getByCourseReturnsPayments() throws Exception {
        when(paymentService.getPaymentsByCourse(6)).thenReturn(List.of(paymentResponse()));

        mockMvc.perform(get("/v1/payments/course/6"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].courseId").value(6));
    }

    @Test
    void getTotalAmountReturnsMap() throws Exception {
        when(paymentService.getTotalAmountByStudent(2)).thenReturn(998.0);

        mockMvc.perform(get("/v1/payments/total/2"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.totalAmount").value(998.0));
    }

    @Test
    void subscribeReturnsCreatedSubscription() throws Exception {
        SubscribeRequest request = new SubscribeRequest();
        request.setStudentId(2);
        request.setPlan(Subscription.PlanType.MONTHLY);
        request.setAutoRenew(true);
        when(paymentService.subscribe(any(SubscribeRequest.class))).thenReturn(subscriptionResponse());

        mockMvc.perform(post("/v1/subscriptions")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.subscriptionId").value(1));
    }

    @Test
    void getSubscriptionReturnsServiceResponse() throws Exception {
        when(paymentService.getSubscriptionByStudent(2)).thenReturn(subscriptionResponse());

        mockMvc.perform(get("/v1/subscriptions/student/2"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.studentId").value(2));
    }

    @Test
    void isActiveReturnsBooleanMap() throws Exception {
        when(paymentService.isSubscriptionActive(2)).thenReturn(true);

        mockMvc.perform(get("/v1/subscriptions/active/2"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.isActive").value(true));
    }

    @Test
    void cancelAndRenewReturnServiceResponse() throws Exception {
        when(paymentService.cancelSubscription(2)).thenReturn(subscriptionResponse());
        when(paymentService.renewSubscription(2)).thenReturn(subscriptionResponse());

        mockMvc.perform(put("/v1/subscriptions/cancel/2"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.subscriptionId").value(1));

        mockMvc.perform(put("/v1/subscriptions/renew/2"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.subscriptionId").value(1));
    }

    private PaymentResponse paymentResponse() {
        PaymentResponse response = new PaymentResponse();
        response.setPaymentId(1);
        response.setStudentId(2);
        response.setCourseId(6);
        response.setAmount(499.0);
        response.setStatus(Payment.PaymentStatus.SUCCESS);
        response.setCurrency("INR");
        return response;
    }

    private SubscriptionResponse subscriptionResponse() {
        SubscriptionResponse response = new SubscriptionResponse();
        response.setSubscriptionId(1);
        response.setStudentId(2);
        response.setPlan(Subscription.PlanType.MONTHLY);
        response.setStartDate(LocalDate.now());
        response.setEndDate(LocalDate.now().plusMonths(1));
        response.setStatus(Subscription.SubscriptionStatus.ACTIVE);
        response.setAmountPaid(499.0);
        return response;
    }
}
