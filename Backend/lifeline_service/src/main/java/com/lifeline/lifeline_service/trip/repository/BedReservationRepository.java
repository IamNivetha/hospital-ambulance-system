package com.lifeline.lifeline_service.trip.repository;

import com.lifeline.lifeline_service.trip.entity.BedReservation;
import com.lifeline.lifeline_service.trip.enums.BedReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BedReservationRepository extends JpaRepository<BedReservation, String> {

    /** Find the active lock for a specific trip */
    Optional<BedReservation> findByTripIdAndStatus(String tripId, BedReservationStatus status);

    /** Find all reservations for a trip (any status) */
    List<BedReservation> findByTripId(String tripId);

    /** Find all locked reservations for a hospital org */
    List<BedReservation> findByOrganizationIdAndStatus(String organizationId, BedReservationStatus status);
}
