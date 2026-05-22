package com.edulearn.payment.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class VerifyPaymentRequest {

    @NotNull(message = "Student ID is required")
    private Integer studentId;

    private Integer courseId;

    // Razorpay order ID returned during order creation
    @NotBlank(message = "Razorpay order ID is required")
    private String razorpayOrderId;

    // Razorpay payment ID returned after payment
    @NotBlank(message = "Razorpay payment ID is required")
    private String razorpayPaymentId;

    // Razorpay signature for verification
    @NotBlank(message = "Razorpay signature is required")
    private String razorpaySignature;
}