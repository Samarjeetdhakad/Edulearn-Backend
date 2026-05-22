package com.edulearn.payment.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

import com.edulearn.payment.entity.Subscription;

class SubscriptionMapperTest {

    @Test
    void toSubscriptionResponseCopiesAllFields() {
        Subscription subscription = Subscription.builder()
            .subscriptionId(4)
            .studentId(3)
            .plan(Subscription.PlanType.ANNUAL)
            .startDate(LocalDate.now())
            .endDate(LocalDate.now().plusYears(1))
            .status(Subscription.SubscriptionStatus.ACTIVE)
            .amountPaid(4999.0)
            .autoRenew(true)
            .transactionId("txn_2")
            .createdAt(LocalDateTime.now())
            .build();

        var response = SubscriptionMapper.toSubscriptionResponse(subscription, "Renewed");

        assertThat(response.getSubscriptionId()).isEqualTo(4);
        assertThat(response.getPlan()).isEqualTo(Subscription.PlanType.ANNUAL);
        assertThat(response.getAutoRenew()).isTrue();
        assertThat(response.getMessage()).isEqualTo("Renewed");
    }
}
