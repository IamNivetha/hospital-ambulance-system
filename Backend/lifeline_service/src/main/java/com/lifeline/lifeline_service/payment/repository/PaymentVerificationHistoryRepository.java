package com.lifeline.lifeline_service.payment.repository;

import com.lifeline.lifeline_service.payment.entity.PaymentVerificationHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PaymentVerificationHistoryRepository extends JpaRepository<PaymentVerificationHistory, String> {
    List<PaymentVerificationHistory> findByPaymentIdOrderByVerifiedAtDesc(String paymentId);
}
