package com.edulearn.payment.mapper;
import com.edulearn.payment.dto.SubscriptionResponse;
import com.edulearn.payment.entity.Payment;
import com.edulearn.payment.entity.Subscription;
import org.springframework.stereotype.Component;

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
public class PaymentMapper {

    // ── PAYMENT ───────────────────────────────────────────────────

    // Payment entity  →  PaymentResponse
    // message can be null (used only when there is something to tell the client)
    public static PaymentResponse toPaymentResponse(Payment payment, String message) {
        PaymentResponse res = new PaymentResponse();
        res.setPaymentId(payment.getPaymentId());
        res.setStudentId(payment.getStudentId());
        res.setCourseId(payment.getCourseId());
        res.setAmount(payment.getAmount());
        res.setStatus(payment.getStatus());
        res.setMode(payment.getMode());
        res.setRazorpayOrderId(payment.getRazorpayOrderId());
        res.setTransactionId(payment.getTransactionId());
        res.setCurrency(payment.getCurrency());
        res.setPaidAt(payment.getPaidAt());
        res.setMessage(message);
        return res;
    }

}	


