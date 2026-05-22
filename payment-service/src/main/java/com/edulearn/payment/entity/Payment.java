package com.edulearn.payment.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "payments")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer paymentId;

    // References userId from auth-service
    @Column(nullable = false)
    private Integer studentId;

    // References courseId from course-service (null for subscription)
    private Integer courseId;

    @Column(nullable = false)
    private Double amount;

    // PENDING, SUCCESS, FAILED, REFUNDED
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private PaymentStatus status = PaymentStatus.PENDING;

    // CARD, UPI, WALLET, NETBANKING
    private String mode;

    // Razorpay order ID
    private String razorpayOrderId;

    // Razorpay payment ID (filled after verification)
    private String transactionId;

    // Razorpay signature (filled after verification)
    private String razorpaySignature;

    @Builder.Default
    private String currency = "INR";

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime paidAt;

    public enum PaymentStatus {
        PENDING, SUCCESS, FAILED, REFUNDED
    }
}