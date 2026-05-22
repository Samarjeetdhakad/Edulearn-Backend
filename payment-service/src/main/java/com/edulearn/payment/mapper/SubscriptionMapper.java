package com.edulearn.payment.mapper;

import com.edulearn.payment.dto.PaymentResponse;

import com.edulearn.payment.dto.SubscriptionResponse;
import com.edulearn.payment.entity.Payment;
import com.edulearn.payment.entity.Subscription;
import org.springframework.stereotype.Component;

/**
 * Converts Entity objects (from DB) into Response DTOs (sent to client).
 * Two sections: Payment and Subscription.
 */
@Component
public class SubscriptionMapper {

    // ── SUBSCRIPTION ──────────────────────────────────────────────

    // Subscription entity  →  SubscriptionResponse
    // message can be null
    public static SubscriptionResponse toSubscriptionResponse(Subscription sub, String message) {
        SubscriptionResponse res = new SubscriptionResponse();
        res.setSubscriptionId(sub.getSubscriptionId());
        res.setStudentId(sub.getStudentId());
        res.setPlan(sub.getPlan());
        res.setStartDate(sub.getStartDate());
        res.setEndDate(sub.getEndDate());
        res.setStatus(sub.getStatus());
        res.setAmountPaid(sub.getAmountPaid());
        res.setAutoRenew(sub.getAutoRenew());
        res.setTransactionId(sub.getTransactionId());
        res.setCreatedAt(sub.getCreatedAt());
        res.setMessage(message);
        return res;
    }
}