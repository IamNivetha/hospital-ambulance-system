package com.lifeline.lifeline_service.trip.repository;

import com.lifeline.lifeline_service.trip.entity.Trip;
import com.lifeline.lifeline_service.trip.enums.TripStatus;
import com.lifeline.lifeline_service.trip.enums.HospitalNetworkStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TripRepository extends JpaRepository<Trip, String> {
    Optional<Trip> findByRequestId(String requestId);
    List<Trip> findByPatientIdOrderByCreatedAtDesc(Long patientId);
    List<Trip> findByDriverIdOrderByCreatedAtDesc(String driverId);
    List<Trip> findByAmbulanceIdAndStatusIn(String ambulanceId, List<TripStatus> statuses);
    Optional<Trip> findByDriverIdAndStatusIn(String driverId, List<TripStatus> statuses);
    List<Trip> findByHospitalOrganizationIdAndStatusAndHospitalNetworkStatus(
            String hospitalOrganizationId, TripStatus status, HospitalNetworkStatus hospitalNetworkStatus
    );

    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("SELECT t FROM Trip t WHERE t.tripId = :tripId")
    Optional<Trip> findByIdForUpdate(String tripId);
}
