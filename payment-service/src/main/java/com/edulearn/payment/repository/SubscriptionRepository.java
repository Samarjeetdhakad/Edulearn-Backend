package com.edulearn.payment.repository;

import com.edulearn.payment.entity.Subscription;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface SubscriptionRepository
        extends JpaRepository<Subscription, Integer> {

    List<Subscription> findByStudentId(Integer studentId);

    Optional<Subscription> findByStudentIdAndStatus(
            Integer studentId, Subscription.SubscriptionStatus status);

    List<Subscription> findByEndDateBefore(LocalDate date);

    long countByPlan(Subscription.PlanType plan);
}