package com.lifeline.lifeline_service.trip.repository;

import com.lifeline.lifeline_service.trip.entity.TripStatusHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TripStatusHistoryRepository extends JpaRepository<TripStatusHistory, String> {
    List<TripStatusHistory> findByTripIdOrderByChangedAtDesc(String tripId);
}
