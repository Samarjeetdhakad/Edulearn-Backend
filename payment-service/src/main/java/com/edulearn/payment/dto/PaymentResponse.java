package com.edulearn.payment.dto;

import com.edulearn.payment.entity.Payment;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor

public class PaymentResponse {

    private Integer paymentId;
    private Integer studentId;
    private Integer courseId;
    private Double amount;
    private Payment.PaymentStatus status;
    private String mode;
    private String razorpayOrderId;
    private String transactionId;
    private String currency;
    private LocalDateTime paidAt;
    private String message;
}