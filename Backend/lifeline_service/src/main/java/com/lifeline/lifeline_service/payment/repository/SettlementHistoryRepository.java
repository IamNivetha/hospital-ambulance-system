package com.lifeline.lifeline_service.payment.repository;

import com.lifeline.lifeline_service.payment.entity.SettlementHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SettlementHistoryRepository extends JpaRepository<SettlementHistory, String> {
    List<SettlementHistory> findBySettlementIdOrderByChangedAtDesc(String settlementId);
}
