package com.lifeline.lifeline_service.trip.repository;

import com.lifeline.lifeline_service.trip.entity.TripCancellation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TripCancellationRepository extends JpaRepository<TripCancellation, String> {
    Optional<TripCancellation> findByTripId(String tripId);
}
