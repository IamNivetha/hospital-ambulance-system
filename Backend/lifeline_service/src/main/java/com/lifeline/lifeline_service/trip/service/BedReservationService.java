package com.lifeline.lifeline_service.trip.service;

import com.lifeline.lifeline_service.common.exception.ResourceNotFoundException;
import com.lifeline.lifeline_service.exception.BadRequestException;
import com.lifeline.lifeline_service.hospital.enums.WardType;
import com.lifeline.lifeline_service.hospital.repository.HospitalBedAvailabilityRepository;
import com.lifeline.lifeline_service.trip.dto.BedReassignRequest;
import com.lifeline.lifeline_service.trip.dto.BedReleaseRequest;
import com.lifeline.lifeline_service.trip.dto.BedReservationRequest;
import com.lifeline.lifeline_service.trip.dto.BedReservationResponse;
import com.lifeline.lifeline_service.trip.entity.BedReservation;
import com.lifeline.lifeline_service.trip.enums.BedReservationStatus;
import com.lifeline.lifeline_service.trip.repository.BedReservationRepository;
import com.lifeline.lifeline_service.trip.repository.TripRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BedReservationService {

    private final BedReservationRepository reservationRepository;
    private final HospitalBedAvailabilityRepository availabilityRepository;
    private final TripRepository tripRepository;

    // =========================================================================
    // LOCK — called when a trip is assigned to a hospital
    // =========================================================================

    /**
     * Lock a bed for a trip at a hospital.
     *
     * Steps (in one @Transactional):
     * 1. Verify trip exists.
     * 2. Check no active lock already exists for this trip.
     * 3. Verify the hospital has an availability record for this ward type.
     * 4. Verify available_count > 0 (enough free beds).
     * 5. Save a BedReservation with status=locked.
     * 6. Increment locked_count in hospital_bed_availability → MySQL recomputes available_count.
     */
    @Transactional
    public BedReservationResponse lockBed(BedReservationRequest request) {
        // 1. Trip must exist
        tripRepository.findById(request.getTripId())
                .orElseThrow(() -> new ResourceNotFoundException("Trip not found: " + request.getTripId()));

        // 2. No existing active lock for this trip
        if (reservationRepository.findByTripIdAndStatus(request.getTripId(), BedReservationStatus.locked).isPresent()) {
            throw new BadRequestException("A bed is already locked for trip: " + request.getTripId());
        }

        // 3 & 4. Verify availability record (with pessimistic write lock) and free beds
        var availability = availabilityRepository
                .findByOrganizationIdAndWardTypeForUpdate(request.getOrganizationId(), request.getWardType())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No bed availability record found for org=" + request.getOrganizationId()
                        + " ward=" + request.getWardType()));

        if (availability.getAvailableCount() == null || availability.getAvailableCount() <= 0) {
            throw new BadRequestException(
                    "No available beds for ward type " + request.getWardType()
                    + " at organization " + request.getOrganizationId());
        }

        // 5. Save reservation
        BedReservation reservation = BedReservation.builder()
                .tripId(request.getTripId())
                .organizationId(request.getOrganizationId())
                .wardType(request.getWardType())
                .status(BedReservationStatus.locked)
                .build();
        reservation = reservationRepository.save(reservation);

        // 6. Increment locked_count
        availabilityRepository.incrementLockedCount(request.getOrganizationId(), request.getWardType());

        return toResponse(reservation);
    }

    // =========================================================================
    // RELEASE — called when trip is completed, cancelled, or hospital changes
    // =========================================================================

    /**
     * Release a locked bed back to the hospital pool.
     *
     * Steps (in one @Transactional):
     * 1. Find the active (locked) reservation for the trip.
     * 2. Mark it released with timestamp and reason.
     * 3. Decrement locked_count in hospital_bed_availability.
     */
    @Transactional
    public BedReservationResponse releaseBed(BedReleaseRequest request) {
        BedReservation reservation = reservationRepository
                .findByTripIdAndStatus(request.getTripId(), BedReservationStatus.locked)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No locked bed reservation found for trip: " + request.getTripId()));

        String orgId   = reservation.getOrganizationId();
        WardType ward  = reservation.getWardType();

        reservation.setStatus(BedReservationStatus.released);
        reservation.setReleasedAt(LocalDateTime.now());
        reservation.setReleaseReason(
                request.getReleaseReason() != null ? request.getReleaseReason() : "Released");
        reservationRepository.save(reservation);

        availabilityRepository.decrementLockedCount(orgId, ward);

        return toResponse(reservation);
    }

    // =========================================================================
    // CONFIRM — bed is physically occupied (patient handed over to hospital)
    // =========================================================================

    /**
     * Confirm a locked bed — transitions status from locked → confirmed.
     * Decrements locked_count and increments occupied_count.
     *
     * NOTE: occupied_count is a regular writable column (not generated),
     * so we use a direct @Modifying query in the repository.
     */
    @Transactional
    public BedReservationResponse confirmBed(String tripId) {
        BedReservation reservation = reservationRepository
                .findByTripIdAndStatus(tripId, BedReservationStatus.locked)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No locked bed reservation found for trip: " + tripId));

        String orgId  = reservation.getOrganizationId();
        WardType ward = reservation.getWardType();

        reservation.setStatus(BedReservationStatus.confirmed);
        reservation.setReleasedAt(LocalDateTime.now());
        reservation.setReleaseReason("Patient handed over and bed confirmed");
        reservationRepository.save(reservation);

        // Release the lock (locked → confirmed means bed moves from locked to occupied)
        availabilityRepository.decrementLockedCount(orgId, ward);
        availabilityRepository.incrementOccupiedCount(orgId, ward);

        return toResponse(reservation);
    }

    // =========================================================================
    // HOSPITAL SWAP — old hospital released, new hospital locked, one transaction
    // =========================================================================

    /**
     * Reassign the bed from one hospital to another in a single @Transactional.
     *
     * Logic:
     * 1. Find the active locked reservation for the trip (old hospital).
     * 2. Release it: status=released, decrement old hospital locked_count.
     * 3. Verify new hospital has availability and free beds.
     * 4. Create a new locked reservation for the new hospital.
     * 5. Increment new hospital locked_count.
     *
     * This is the Spring Boot equivalent of the DB trigger you discussed earlier.
     */
    @Transactional
    public BedReservationResponse reassignHospital(BedReassignRequest request) {
        // 1. Find old locked reservation
        BedReservation oldReservation = reservationRepository
                .findByTripIdAndStatus(request.getTripId(), BedReservationStatus.locked)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No locked bed reservation found for trip: " + request.getTripId()));

        String oldOrgId   = oldReservation.getOrganizationId();
        WardType wardType = request.getWardType();

        // 2. Release old reservation
        oldReservation.setStatus(BedReservationStatus.released);
        oldReservation.setReleasedAt(LocalDateTime.now());
        oldReservation.setReleaseReason(
                request.getReason() != null ? request.getReason() : "Reassigned to another hospital");
        reservationRepository.save(oldReservation);
        availabilityRepository.decrementLockedCount(oldOrgId, oldReservation.getWardType());

        // 3. Verify new hospital has availability (with pessimistic write lock)
        var newAvailability = availabilityRepository
                .findByOrganizationIdAndWardTypeForUpdate(request.getNewOrganizationId(), wardType)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No bed availability record at new hospital org=" + request.getNewOrganizationId()
                        + " ward=" + wardType));

        if (newAvailability.getAvailableCount() == null || newAvailability.getAvailableCount() <= 0) {
            throw new BadRequestException(
                    "New hospital has no available beds for ward type " + wardType);
        }

        // 4. Create new locked reservation
        BedReservation newReservation = BedReservation.builder()
                .tripId(request.getTripId())
                .organizationId(request.getNewOrganizationId())
                .wardType(wardType)
                .status(BedReservationStatus.locked)
                .build();
        newReservation = reservationRepository.save(newReservation);

        // 5. Increment new hospital locked_count
        availabilityRepository.incrementLockedCount(request.getNewOrganizationId(), wardType);

        return toResponse(newReservation);
    }

    // =========================================================================
    // QUERIES
    // =========================================================================

    @Transactional(readOnly = true)
    public List<BedReservationResponse> getByTrip(String tripId) {
        return reservationRepository.findByTripId(tripId)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<BedReservationResponse> getLockedByHospital(String organizationId) {
        return reservationRepository.findByOrganizationIdAndStatus(organizationId, BedReservationStatus.locked)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    // =========================================================================
    // Mapper
    // =========================================================================

    private BedReservationResponse toResponse(BedReservation r) {
        return BedReservationResponse.builder()
                .reservationId(r.getReservationId())
                .tripId(r.getTripId())
                .organizationId(r.getOrganizationId())
                .wardType(r.getWardType())
                .status(r.getStatus())
                .lockedAt(r.getLockedAt())
                .releasedAt(r.getReleasedAt())
                .releaseReason(r.getReleaseReason())
                .build();
    }
}
