package com.edulearn.payment.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

import com.edulearn.payment.entity.Payment;

class PaymentMapperTest {

    @Test
    void toPaymentResponseCopiesAllFields() {
        Payment payment = Payment.builder()
            .paymentId(7)
            .studentId(3)
            .courseId(9)
            .amount(299.0)
            .status(Payment.PaymentStatus.SUCCESS)
            .mode("UPI")
            .razorpayOrderId("order_1")
            .transactionId("txn_1")
            .currency("INR")
            .paidAt(LocalDateTime.now())
            .build();

        var response = PaymentMapper.toPaymentResponse(payment, "Completed");

        assertThat(response.getPaymentId()).isEqualTo(7);
        assertThat(response.getStatus()).isEqualTo(Payment.PaymentStatus.SUCCESS);
        assertThat(response.getMode()).isEqualTo("UPI");
        assertThat(response.getMessage()).isEqualTo("Completed");
    }
}
