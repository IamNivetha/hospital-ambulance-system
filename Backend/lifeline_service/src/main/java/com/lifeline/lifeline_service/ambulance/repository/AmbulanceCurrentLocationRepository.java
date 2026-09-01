package com.lifeline.lifeline_service.ambulance.repository;

import com.lifeline.lifeline_service.ambulance.entity.AmbulanceCurrentLocation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AmbulanceCurrentLocationRepository extends JpaRepository<AmbulanceCurrentLocation, String> {
}
