package com.edulearn.payment.controller;

import com.edulearn.payment.dto.*;
import com.edulearn.payment.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * REST controller — receives HTTP requests and delegates to PaymentService.
 * No business logic here, just routing.
 */
@RestController
@RequestMapping("/v1")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    // ── PAYMENT ENDPOINTS ─────────────────────────────────────────
    
    @GetMapping("/payments/all")
    public ResponseEntity<List<PaymentResponse>> getAllPayments() {
        return ResponseEntity.ok(paymentService.getAllPayments());
    }

    // POST /v1/payments/create-order
    @PostMapping("/payments/create-order")
    public ResponseEntity<Map<String, Object>> createOrder(
            @Valid @RequestBody CreateOrderRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(paymentService.createRazorpayOrder(request));
    }

    // POST /v1/payments/verify
    @PostMapping("/payments/verify")
    public ResponseEntity<PaymentResponse> verifyPayment(
            @Valid @RequestBody VerifyPaymentRequest request) {
        return ResponseEntity.ok(paymentService.verifyAndSavePayment(request));
    }

    // POST /v1/payments/{paymentId}/refund
    @PostMapping("/payments/{paymentId}/refund")
    public ResponseEntity<PaymentResponse> refundPayment(
            @PathVariable Integer paymentId) {
        return ResponseEntity.ok(paymentService.refundPayment(paymentId));
    }

    // GET /v1/payments/student/{studentId}
    @GetMapping("/payments/student/{studentId}")
    public ResponseEntity<List<PaymentResponse>> getByStudent(
            @PathVariable Integer studentId) {
        return ResponseEntity.ok(paymentService.getPaymentsByStudent(studentId));
    }

    // GET /v1/payments/course/{courseId}
    @GetMapping("/payments/course/{courseId}")
    public ResponseEntity<List<PaymentResponse>> getByCourse(
            @PathVariable Integer courseId) {
        return ResponseEntity.ok(paymentService.getPaymentsByCourse(courseId));
    }

    // GET /v1/payments/total/{studentId}
    @GetMapping("/payments/total/{studentId}")
    public ResponseEntity<Map<String, Double>> getTotalAmount(
            @PathVariable Integer studentId) {
        return ResponseEntity.ok(Map.of("totalAmount",
                paymentService.getTotalAmountByStudent(studentId)));
    }

    // ── SUBSCRIPTION ENDPOINTS ────────────────────────────────────

    // POST /v1/subscriptions
    @PostMapping("/subscriptions")
    public ResponseEntity<SubscriptionResponse> subscribe(
            @Valid @RequestBody SubscribeRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(paymentService.subscribe(request));
    }

    // GET /v1/subscriptions/student/{studentId}
    @GetMapping("/subscriptions/student/{studentId}")
    public ResponseEntity<SubscriptionResponse> getSubscription(
            @PathVariable Integer studentId) {
        return ResponseEntity.ok(paymentService.getSubscriptionByStudent(studentId));
    }

    // GET /v1/subscriptions/active/{studentId}
    @GetMapping("/subscriptions/active/{studentId}")
    public ResponseEntity<Map<String, Boolean>> isActive(
            @PathVariable Integer studentId) {
        return ResponseEntity.ok(Map.of("isActive",
                paymentService.isSubscriptionActive(studentId)));
    }

    // PUT /v1/subscriptions/cancel/{studentId}
    @PutMapping("/subscriptions/cancel/{studentId}")
    public ResponseEntity<SubscriptionResponse> cancel(
            @PathVariable Integer studentId) {
        return ResponseEntity.ok(paymentService.cancelSubscription(studentId));
    }

    // PUT /v1/subscriptions/renew/{studentId}
    @PutMapping("/subscriptions/renew/{studentId}")
    public ResponseEntity<SubscriptionResponse> renew(
            @PathVariable Integer studentId) {
        return ResponseEntity.ok(paymentService.renewSubscription(studentId));
    }
}
