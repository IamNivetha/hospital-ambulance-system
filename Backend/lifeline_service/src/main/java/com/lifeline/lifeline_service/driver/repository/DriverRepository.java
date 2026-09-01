package com.lifeline.lifeline_service.driver.repository;

import com.lifeline.lifeline_service.driver.entity.Driver;
import com.lifeline.lifeline_service.driver.enums.DriverStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DriverRepository extends JpaRepository<Driver, String> {

    Optional<Driver> findByUserId(Long userId);

    List<Driver> findByOrganizationId(String organizationId);

    List<Driver> findByOrganizationIdAndStatus(String organizationId, DriverStatus status);

    boolean existsByUserId(Long userId);

    boolean existsByOrganizationIdAndAadharHash(String organizationId, String aadharHash);
}
