package com.lifeline.lifeline_service.payment.repository;

import com.lifeline.lifeline_service.payment.entity.SettlementPayment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SettlementPaymentRepository extends JpaRepository<SettlementPayment, String> {
    List<SettlementPayment> findBySettlementId(String settlementId);
    boolean existsByPaymentId(String paymentId);
}
