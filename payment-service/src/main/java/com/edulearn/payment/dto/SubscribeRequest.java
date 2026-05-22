package com.edulearn.payment.dto;

import com.edulearn.payment.entity.Subscription;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class SubscribeRequest {

    @NotNull(message = "Student ID is required")
    private Integer studentId;

    @NotNull(message = "Plan is required")
    private Subscription.PlanType plan;

    private Boolean autoRenew = false;

    // Razorpay payment ID for paid plans
    private String transactionId;
}