package com.lifeline.lifeline_service.driver.repository;

import com.lifeline.lifeline_service.driver.entity.DriverShiftHistory;
import com.lifeline.lifeline_service.driver.enums.ShiftStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface DriverShiftHistoryRepository extends JpaRepository<DriverShiftHistory, String> {

    Optional<DriverShiftHistory> findByDriverIdAndShiftStatus(String driverId, ShiftStatus status);
}
