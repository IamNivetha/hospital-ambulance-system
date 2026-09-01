package com.lifeline.lifeline_service.driver.repository;

import com.lifeline.lifeline_service.driver.entity.DriverOfflineLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface DriverOfflineLogRepository extends JpaRepository<DriverOfflineLog, String> {

    Optional<DriverOfflineLog> findByDriverIdAndCameOnlineAtIsNull(String driverId);
}
