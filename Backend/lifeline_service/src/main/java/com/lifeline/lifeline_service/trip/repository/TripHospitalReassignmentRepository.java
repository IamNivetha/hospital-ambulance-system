package com.lifeline.lifeline_service.trip.repository;

import com.lifeline.lifeline_service.trip.entity.TripHospitalReassignment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TripHospitalReassignmentRepository extends JpaRepository<TripHospitalReassignment, String> {
    List<TripHospitalReassignment> findByTripIdOrderByReassignedAtDesc(String tripId);
}
