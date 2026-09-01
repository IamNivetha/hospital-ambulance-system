package com.lifeline.lifeline_service.emergency.repository;

import com.lifeline.lifeline_service.emergency.entity.EmergencyCurrentLocation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EmergencyCurrentLocationRepository extends JpaRepository<EmergencyCurrentLocation, String> {
}
