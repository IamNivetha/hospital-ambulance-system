package com.lifeline.lifeline_service.hospital.repository;

import com.lifeline.lifeline_service.hospital.entity.HospitalBedAvailability;
import com.lifeline.lifeline_service.hospital.enums.WardType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/**
 * Read-only for normal usage - see HospitalBedAvailability's javadoc.
 * The two @Modifying queries below are the ONLY write path — they update
 * locked_count directly so MySQL can recompute available_count (GENERATED STORED).
 * We never call save() on HospitalBedAvailability because that would try to
 * write available_count, which MySQL rejects.
 */
public interface HospitalBedAvailabilityRepository extends JpaRepository<HospitalBedAvailability, String> {

    List<HospitalBedAvailability> findByOrganizationId(String organizationId);

    Optional<HospitalBedAvailability> findByOrganizationIdAndWardType(String organizationId, WardType wardType);

    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT a FROM HospitalBedAvailability a WHERE a.organizationId = :orgId AND a.wardType = :wardType")
    Optional<HospitalBedAvailability> findByOrganizationIdAndWardTypeForUpdate(
            @Param("orgId") String organizationId,
            @Param("wardType") WardType wardType);

    /**
     * Increment locked_count by 1 when a bed is locked for a trip.
     * MySQL will automatically recompute available_count (GENERATED STORED).
     */
    @Modifying
    @Query("UPDATE HospitalBedAvailability a SET a.lockedCount = a.lockedCount + 1 " +
           "WHERE a.organizationId = :orgId AND a.wardType = :wardType")
    int incrementLockedCount(@Param("orgId") String organizationId,
                             @Param("wardType") WardType wardType);

    /**
     * Decrement locked_count by 1 when a bed lock is released/confirmed.
     * MySQL will automatically recompute available_count (GENERATED STORED).
     */
    @Modifying
    @Query("UPDATE HospitalBedAvailability a SET a.lockedCount = a.lockedCount - 1 " +
           "WHERE a.organizationId = :orgId AND a.wardType = :wardType AND a.lockedCount > 0")
    int decrementLockedCount(@Param("orgId") String organizationId,
                             @Param("wardType") WardType wardType);

    /**
     * Increment occupied_count by 1 when a bed is confirmed (patient handed over).
     * occupied_count is a regular writable column, not generated.
     */
    @Modifying
    @Query("UPDATE HospitalBedAvailability a SET a.occupiedCount = a.occupiedCount + 1 " +
           "WHERE a.organizationId = :orgId AND a.wardType = :wardType")
    int incrementOccupiedCount(@Param("orgId") String organizationId,
                               @Param("wardType") WardType wardType);
}
