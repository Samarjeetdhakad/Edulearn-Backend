package com.edulearn.payment.dto;

import com.edulearn.payment.entity.Subscription;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor

public class SubscriptionResponse {

    private Integer subscriptionId;
    private Integer studentId;
    private Subscription.PlanType plan;
    private LocalDate startDate;
    private LocalDate endDate;
    private Subscription.SubscriptionStatus status;
    private Double amountPaid;
    private Boolean autoRenew;
    private String transactionId;
    private LocalDateTime createdAt;
    private String message;
}