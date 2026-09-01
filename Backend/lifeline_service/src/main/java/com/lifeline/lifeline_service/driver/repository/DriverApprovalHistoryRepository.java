package com.lifeline.lifeline_service.driver.repository;

import com.lifeline.lifeline_service.driver.entity.DriverApprovalHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DriverApprovalHistoryRepository extends JpaRepository<DriverApprovalHistory, String> {
    List<DriverApprovalHistory> findByDriverIdOrderByActionAtDesc(String driverId);
}
