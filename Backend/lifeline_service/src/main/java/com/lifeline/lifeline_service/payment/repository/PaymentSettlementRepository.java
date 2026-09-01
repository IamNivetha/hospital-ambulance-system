package com.lifeline.lifeline_service.payment.repository;

import com.lifeline.lifeline_service.payment.entity.PaymentSettlement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentSettlementRepository extends JpaRepository<PaymentSettlement, String> {
    Optional<PaymentSettlement> findBySettlementReference(String settlementReference);
    List<PaymentSettlement> findByOrganizationIdOrderByCreatedAtDesc(String organizationId);
}
