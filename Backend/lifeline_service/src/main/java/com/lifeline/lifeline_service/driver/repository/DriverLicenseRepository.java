package com.lifeline.lifeline_service.driver.repository;

import com.lifeline.lifeline_service.driver.entity.DriverLicense;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface DriverLicenseRepository extends JpaRepository<DriverLicense, String> {
    Optional<DriverLicense> findByDriverId(String driverId);
    boolean existsByLicenseNumber(String licenseNumber);
}
