package com.lifeline.lifeline_service.trip.repository;

import com.lifeline.lifeline_service.trip.entity.TripDispatchLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TripDispatchLogRepository extends JpaRepository<TripDispatchLog, String> {
    List<TripDispatchLog> findByTripIdOrderByCreatedAtDesc(String tripId);
    long countByTripId(String tripId);
    List<TripDispatchLog> findByDriverIdAndCreatedAtAfter(String driverId, java.time.LocalDateTime dateTime);
}
