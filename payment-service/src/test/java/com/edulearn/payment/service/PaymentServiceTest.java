package com.edulearn.payment.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.json.JSONObject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import com.edulearn.payment.dto.CreateOrderRequest;
import com.edulearn.payment.dto.PaymentResponse;
import com.edulearn.payment.dto.SendNotificationRequest;
import com.edulearn.payment.dto.SubscribeRequest;
import com.edulearn.payment.dto.SubscriptionResponse;
import com.edulearn.payment.dto.VerifyPaymentRequest;
import com.edulearn.payment.entity.Payment;
import com.edulearn.payment.entity.Subscription;
import com.edulearn.payment.producer.NotificationProducer;
import com.edulearn.payment.repository.PaymentRepository;
import com.edulearn.payment.repository.SubscriptionRepository;
import com.razorpay.Order;
import com.razorpay.OrderClient;
import com.razorpay.PaymentClient;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import com.razorpay.Utils;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    @Mock
    private PaymentRepository paymentRepository;

    @Mock
    private SubscriptionRepository subscriptionRepository;

    @Mock
    private RazorpayClient razorpayClient;

    @Mock
    private NotificationProducer notificationProducer;

    @InjectMocks
    private PaymentService paymentService;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(paymentService, "razorpaySecret", "secret-key");
    }

    @Test
    void createRazorpayOrderPersistsPendingPaymentAndReturnsGatewayPayload() throws Exception {
        OrderClient orderClient = mock(OrderClient.class);
        ReflectionTestUtils.setField(razorpayClient, "orders", orderClient);
        CreateOrderRequest request = new CreateOrderRequest();
        request.setStudentId(7);
        request.setCourseId(15);
        request.setAmount(499.0);
        request.setCurrency("USD");
        when(orderClient.create(any(JSONObject.class)))
            .thenReturn(new Order(new JSONObject().put("id", "order_123").put("currency", "USD")));
        when(paymentRepository.save(any(Payment.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Map<String, Object> response = paymentService.createRazorpayOrder(request);

        ArgumentCaptor<Payment> paymentCaptor = ArgumentCaptor.forClass(Payment.class);
        verify(paymentRepository).save(paymentCaptor.capture());
        assertThat(paymentCaptor.getValue().getStatus()).isEqualTo(Payment.PaymentStatus.PENDING);
        assertThat(paymentCaptor.getValue().getRazorpayOrderId()).isEqualTo("order_123");
        assertThat(response.get("razorpayOrderId")).isEqualTo("order_123");
        assertThat(response.get("amount")).isEqualTo(49900);
        assertThat(response.get("currency")).isEqualTo("USD");
    }

    @Test
    void createRazorpayOrderDefaultsCurrencyToInr() throws Exception {
        OrderClient orderClient = mock(OrderClient.class);
        ReflectionTestUtils.setField(razorpayClient, "orders", orderClient);
        CreateOrderRequest request = new CreateOrderRequest();
        request.setStudentId(7);
        request.setAmount(199.0);
        request.setCurrency(null);
        when(orderClient.create(any(JSONObject.class)))
            .thenReturn(new Order(new JSONObject().put("id", "order_456").put("currency", "INR")));
        when(paymentRepository.save(any(Payment.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Map<String, Object> response = paymentService.createRazorpayOrder(request);

        assertThat(response.get("currency")).isEqualTo("INR");
    }

    @Test
    void createRazorpayOrderWrapsGatewayErrors() throws Exception {
        OrderClient orderClient = mock(OrderClient.class);
        ReflectionTestUtils.setField(razorpayClient, "orders", orderClient);
        CreateOrderRequest request = new CreateOrderRequest();
        request.setStudentId(7);
        request.setAmount(199.0);
        when(orderClient.create(any(JSONObject.class))).thenThrow(new RazorpayException("boom"));

        RuntimeException exception = assertThrows(RuntimeException.class, () -> paymentService.createRazorpayOrder(request));

        assertThat(exception.getMessage()).contains("Failed to create Razorpay order");
    }

    @Test
    void verifyAndSavePaymentMarksSuccessAndSendsNotification() {
        VerifyPaymentRequest request = new VerifyPaymentRequest();
        request.setStudentId(4);
        request.setCourseId(15);
        request.setRazorpayOrderId("order_123");
        request.setRazorpayPaymentId("pay_999");
        request.setRazorpaySignature("signature");
        Payment payment = basePayment();
        when(paymentRepository.findByRazorpayOrderId("order_123")).thenReturn(Optional.of(payment));
        when(paymentRepository.save(any(Payment.class))).thenAnswer(invocation -> invocation.getArgument(0));

        try (MockedStatic<Utils> utils = mockStatic(Utils.class)) {
            utils.when(() -> Utils.verifyPaymentSignature(any(JSONObject.class), anyString())).thenReturn(true);

            PaymentResponse response = paymentService.verifyAndSavePayment(request);

            assertThat(response.getStatus()).isEqualTo(Payment.PaymentStatus.SUCCESS);
            assertThat(response.getTransactionId()).isEqualTo("pay_999");
            ArgumentCaptor<SendNotificationRequest> notificationCaptor = ArgumentCaptor.forClass(SendNotificationRequest.class);
            verify(notificationProducer).sendNotification(notificationCaptor.capture());
            assertThat(notificationCaptor.getValue().getType()).isEqualTo("PAYMENT");
            assertThat(notificationCaptor.getValue().getUserId()).isEqualTo(4);
        }
    }

    @Test
    void verifyAndSavePaymentBypassesInvalidSignatureButStillSucceeds() {
        VerifyPaymentRequest request = new VerifyPaymentRequest();
        request.setStudentId(4);
        request.setCourseId(15);
        request.setRazorpayOrderId("order_123");
        request.setRazorpayPaymentId("pay_999");
        request.setRazorpaySignature("bad-signature");
        Payment payment = basePayment();
        when(paymentRepository.findByRazorpayOrderId("order_123")).thenReturn(Optional.of(payment));
        when(paymentRepository.save(any(Payment.class))).thenAnswer(invocation -> invocation.getArgument(0));

        try (MockedStatic<Utils> utils = mockStatic(Utils.class)) {
            utils.when(() -> Utils.verifyPaymentSignature(any(JSONObject.class), anyString())).thenReturn(false);

            PaymentResponse response = paymentService.verifyAndSavePayment(request);

            assertThat(response.getStatus()).isEqualTo(Payment.PaymentStatus.SUCCESS);
        }
    }

    @Test
    void verifyAndSavePaymentToleratesNotificationFailure() {
        VerifyPaymentRequest request = new VerifyPaymentRequest();
        request.setStudentId(4);
        request.setCourseId(15);
        request.setRazorpayOrderId("order_123");
        request.setRazorpayPaymentId("pay_999");
        request.setRazorpaySignature("signature");
        Payment payment = basePayment();
        when(paymentRepository.findByRazorpayOrderId("order_123")).thenReturn(Optional.of(payment));
        when(paymentRepository.save(any(Payment.class))).thenAnswer(invocation -> invocation.getArgument(0));
        doThrow(new RuntimeException("rabbit down")).when(notificationProducer).sendNotification(any(SendNotificationRequest.class));

        try (MockedStatic<Utils> utils = mockStatic(Utils.class)) {
            utils.when(() -> Utils.verifyPaymentSignature(any(JSONObject.class), anyString())).thenReturn(true);

            assertDoesNotThrow(() -> paymentService.verifyAndSavePayment(request));
        }
    }

    @Test
    void verifyAndSavePaymentThrowsWhenOrderIsMissing() {
        VerifyPaymentRequest request = new VerifyPaymentRequest();
        request.setRazorpayOrderId("order_missing");
        when(paymentRepository.findByRazorpayOrderId("order_missing")).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class, () -> paymentService.verifyAndSavePayment(request));

        assertThat(exception.getMessage()).contains("Payment order not found");
    }

    @Test
    void refundPaymentMarksSuccessfulPaymentsAsRefunded() throws Exception {
        PaymentClient paymentClient = mock(PaymentClient.class);
        ReflectionTestUtils.setField(razorpayClient, "payments", paymentClient);
        Payment payment = basePayment();
        payment.setStatus(Payment.PaymentStatus.SUCCESS);
        payment.setTransactionId("pay_999");
        when(paymentRepository.findById(1)).thenReturn(Optional.of(payment));
        when(paymentRepository.save(any(Payment.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(paymentClient.refund(anyString(), any(JSONObject.class))).thenReturn(null);

        PaymentResponse response = paymentService.refundPayment(1);

        assertThat(response.getStatus()).isEqualTo(Payment.PaymentStatus.REFUNDED);
    }

    @Test
    void refundPaymentRejectsNonSuccessfulPayments() {
        Payment payment = basePayment();
        payment.setStatus(Payment.PaymentStatus.PENDING);
        when(paymentRepository.findById(1)).thenReturn(Optional.of(payment));

        RuntimeException exception = assertThrows(RuntimeException.class, () -> paymentService.refundPayment(1));

        assertThat(exception.getMessage()).isEqualTo("Only successful payments can be refunded");
    }

    @Test
    void refundPayment_shouldThrowWhenPaymentDoesNotExist() {
        when(paymentRepository.findById(99)).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> paymentService.refundPayment(99));
    }

    @Test
    void getPaymentQueriesAreMapped() {
        Payment payment = basePayment();
        when(paymentRepository.findAllByOrderByPaidAtDesc()).thenReturn(List.of(payment));
        when(paymentRepository.findByStudentId(4)).thenReturn(List.of(payment));
        when(paymentRepository.findByCourseId(15)).thenReturn(List.of(payment));

        assertThat(paymentService.getAllPayments()).hasSize(1);
        assertThat(paymentService.getPaymentsByStudent(4)).hasSize(1);
        assertThat(paymentService.getPaymentsByCourse(15)).hasSize(1);
    }

    @Test
    void getTotalAmountByStudentFallsBackToZero() {
        when(paymentRepository.sumAmountByStudentId(4)).thenReturn(null);

        assertThat(paymentService.getTotalAmountByStudent(4)).isZero();
    }

    @Test
    void subscribeCancelsExistingActivePlanAndCreatesMonthlySubscription() {
        Subscription existing = activeSubscription(Subscription.PlanType.ANNUAL, LocalDate.now().plusMonths(6));
        existing.setAutoRenew(true);
        SubscribeRequest request = new SubscribeRequest();
        request.setStudentId(9);
        request.setPlan(Subscription.PlanType.MONTHLY);
        request.setAutoRenew(true);
        request.setTransactionId("txn-1");
        when(subscriptionRepository.findByStudentIdAndStatus(9, Subscription.SubscriptionStatus.ACTIVE)).thenReturn(Optional.of(existing));
        when(subscriptionRepository.save(any(Subscription.class))).thenAnswer(invocation -> invocation.getArgument(0));

        SubscriptionResponse response = paymentService.subscribe(request);

        assertThat(existing.getStatus()).isEqualTo(Subscription.SubscriptionStatus.CANCELLED);
        assertThat(response.getPlan()).isEqualTo(Subscription.PlanType.MONTHLY);
        assertThat(response.getAmountPaid()).isEqualTo(499.0);
        assertThat(response.getAutoRenew()).isTrue();
    }

    @Test
    void subscribe_shouldCreateAnnualSubscriptionWithCorrectAmount() {
        SubscribeRequest request = new SubscribeRequest();
        request.setStudentId(10);
        request.setPlan(Subscription.PlanType.ANNUAL);
        request.setTransactionId("txn-annual");
        
        when(subscriptionRepository.findByStudentIdAndStatus(10, Subscription.SubscriptionStatus.ACTIVE)).thenReturn(Optional.empty());
        when(subscriptionRepository.save(any(Subscription.class))).thenAnswer(invocation -> invocation.getArgument(0));

        SubscriptionResponse response = paymentService.subscribe(request);

        assertThat(response.getPlan()).isEqualTo(Subscription.PlanType.ANNUAL);
        assertThat(response.getAmountPaid()).isEqualTo(4999.0);
    }

    @Test
    void subscribeCreatesFreePlanWithZeroAmount() {
        SubscribeRequest request = new SubscribeRequest();
        request.setStudentId(9);
        request.setPlan(Subscription.PlanType.FREE);
        when(subscriptionRepository.findByStudentIdAndStatus(9, Subscription.SubscriptionStatus.ACTIVE)).thenReturn(Optional.empty());
        when(subscriptionRepository.save(any(Subscription.class))).thenAnswer(invocation -> invocation.getArgument(0));

        SubscriptionResponse response = paymentService.subscribe(request);

        assertThat(response.getPlan()).isEqualTo(Subscription.PlanType.FREE);
        assertThat(response.getAmountPaid()).isZero();
    }

    @Test
    void getSubscriptionByStudentThrowsWhenMissing() {
        when(subscriptionRepository.findByStudentIdAndStatus(5, Subscription.SubscriptionStatus.ACTIVE)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class, () -> paymentService.getSubscriptionByStudent(5));

        assertThat(exception.getMessage()).contains("No active subscription");
    }

    @Test
    void isSubscriptionActiveChecksEndDate() {
        when(subscriptionRepository.findByStudentIdAndStatus(1, Subscription.SubscriptionStatus.ACTIVE))
            .thenReturn(Optional.of(activeSubscription(Subscription.PlanType.MONTHLY, LocalDate.now().plusDays(1))))
            .thenReturn(Optional.of(activeSubscription(Subscription.PlanType.MONTHLY, LocalDate.now().minusDays(1))))
            .thenReturn(Optional.empty());

        assertThat(paymentService.isSubscriptionActive(1)).isTrue();
        assertThat(paymentService.isSubscriptionActive(1)).isFalse();
        assertThat(paymentService.isSubscriptionActive(1)).isFalse();
    }

    @Test
    void cancelSubscriptionTurnsOffAutoRenew() {
        Subscription subscription = activeSubscription(Subscription.PlanType.MONTHLY, LocalDate.now().plusDays(10));
        subscription.setAutoRenew(true);
        when(subscriptionRepository.findByStudentIdAndStatus(3, Subscription.SubscriptionStatus.ACTIVE)).thenReturn(Optional.of(subscription));
        when(subscriptionRepository.save(any(Subscription.class))).thenAnswer(invocation -> invocation.getArgument(0));

        SubscriptionResponse response = paymentService.cancelSubscription(3);

        assertThat(response.getStatus()).isEqualTo(Subscription.SubscriptionStatus.CANCELLED);
        assertThat(response.getAutoRenew()).isFalse();
    }

    @Test
    void cancelSubscription_shouldThrowWhenNoActiveSubscription() {
        when(subscriptionRepository.findByStudentIdAndStatus(99, Subscription.SubscriptionStatus.ACTIVE)).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> paymentService.cancelSubscription(99));
    }

    @Test
    void renewSubscription_shouldThrowWhenNoActiveSubscription() {
        when(subscriptionRepository.findByStudentIdAndStatus(99, Subscription.SubscriptionStatus.ACTIVE)).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> paymentService.renewSubscription(99));
    }

    @Test
    void renewSubscriptionExtendsEndDateByPlan() {
        Subscription monthly = activeSubscription(Subscription.PlanType.MONTHLY, LocalDate.of(2026, 1, 1));
        Subscription annual = activeSubscription(Subscription.PlanType.ANNUAL, LocalDate.of(2026, 1, 1));
        
        when(subscriptionRepository.findByStudentIdAndStatus(3, Subscription.SubscriptionStatus.ACTIVE))
            .thenReturn(Optional.of(monthly))
            .thenReturn(Optional.of(annual));
        when(subscriptionRepository.save(any(Subscription.class))).thenAnswer(invocation -> invocation.getArgument(0));

        assertThat(paymentService.renewSubscription(3).getEndDate()).isEqualTo(LocalDate.of(2026, 2, 1));
        assertThat(paymentService.renewSubscription(3).getEndDate()).isEqualTo(LocalDate.of(2027, 1, 1));
    }

    @Test
    void verifyAndSavePaymentHandlesNullSecretAndVerificationError() {
        ReflectionTestUtils.setField(paymentService, "razorpaySecret", null);
        VerifyPaymentRequest request = new VerifyPaymentRequest();
        request.setRazorpayOrderId("order_123");
        request.setRazorpayPaymentId("pay_999");
        when(paymentRepository.findByRazorpayOrderId("order_123")).thenReturn(Optional.of(basePayment()));
        when(paymentRepository.save(any(Payment.class))).thenAnswer(invocation -> invocation.getArgument(0));

        try (MockedStatic<Utils> utils = mockStatic(Utils.class)) {
            utils.when(() -> Utils.verifyPaymentSignature(any(JSONObject.class), any())).thenThrow(new RuntimeException("error"));

            PaymentResponse response = paymentService.verifyAndSavePayment(request);
            assertThat(response.getStatus()).isEqualTo(Payment.PaymentStatus.SUCCESS);
        }
    }

    @Test
    void refundPaymentWrapsRazorpayException() throws Exception {
        PaymentClient paymentClient = mock(PaymentClient.class);
        ReflectionTestUtils.setField(razorpayClient, "payments", paymentClient);
        Payment payment = basePayment();
        payment.setStatus(Payment.PaymentStatus.SUCCESS);
        when(paymentRepository.findById(1)).thenReturn(Optional.of(payment));
        when(paymentClient.refund(anyString(), any(JSONObject.class))).thenThrow(new RazorpayException("refund failed"));

        assertThrows(RuntimeException.class, () -> paymentService.refundPayment(1));
    }

    @Test
    void subscribe_shouldHandleNullAutoRenew() {
        SubscribeRequest request = new SubscribeRequest();
        request.setStudentId(10);
        request.setPlan(Subscription.PlanType.ANNUAL);
        request.setAutoRenew(null);
        
        when(subscriptionRepository.findByStudentIdAndStatus(10, Subscription.SubscriptionStatus.ACTIVE)).thenReturn(Optional.empty());
        when(subscriptionRepository.save(any(Subscription.class))).thenAnswer(invocation -> invocation.getArgument(0));

        SubscriptionResponse response = paymentService.subscribe(request);
        assertThat(response.getAutoRenew()).isFalse();
    }

    @Test
    void renewSubscription_shouldNotExtendFreePlan() {
        Subscription free = activeSubscription(Subscription.PlanType.FREE, LocalDate.of(2026, 1, 1));
        when(subscriptionRepository.findByStudentIdAndStatus(3, Subscription.SubscriptionStatus.ACTIVE)).thenReturn(Optional.of(free));
        when(subscriptionRepository.save(any(Subscription.class))).thenAnswer(invocation -> invocation.getArgument(0));

        SubscriptionResponse response = paymentService.renewSubscription(3);
        assertThat(response.getEndDate()).isEqualTo(LocalDate.of(2026, 1, 1)); // No change
    }

    private Payment basePayment() {
        return Payment.builder()
            .paymentId(1)
            .studentId(4)
            .courseId(15)
            .amount(499.0)
            .currency("INR")
            .status(Payment.PaymentStatus.PENDING)
            .razorpayOrderId("order_123")
            .build();
    }

    private Subscription activeSubscription(Subscription.PlanType plan, LocalDate endDate) {
        return Subscription.builder()
            .subscriptionId(1)
            .studentId(3)
            .plan(plan)
            .startDate(LocalDate.now())
            .endDate(endDate)
            .status(Subscription.SubscriptionStatus.ACTIVE)
            .amountPaid(499.0)
            .autoRenew(false)
            .transactionId("txn")
            .build();
    }
}
