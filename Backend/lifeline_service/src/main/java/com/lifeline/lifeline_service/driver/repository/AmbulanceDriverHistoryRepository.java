package com.lifeline.lifeline_service.driver.repository;

import com.lifeline.lifeline_service.driver.entity.AmbulanceDriverHistory;
import com.lifeline.lifeline_service.driver.enums.AssignmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AmbulanceDriverHistoryRepository extends JpaRepository<AmbulanceDriverHistory, String> {

    Optional<AmbulanceDriverHistory> findByDriverIdAndAssignmentStatus(String driverId, AssignmentStatus status);

    Optional<AmbulanceDriverHistory> findByAmbulanceIdAndAssignmentStatus(String ambulanceId, AssignmentStatus status);
}
