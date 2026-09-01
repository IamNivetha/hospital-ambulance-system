package com.lifeline.lifeline_service.trip.entity;

import com.lifeline.lifeline_service.trip.enums.ReassignedByRole;
import com.lifeline.lifeline_service.trip.enums.ReassignmentType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "trip_hospital_reassignments")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TripHospitalReassignment {

    @Id
    @Column(name = "reassignment_id", columnDefinition = "CHAR(36)", updatable = false)
    private String reassignmentId;

    @Column(name = "trip_id", nullable = false, columnDefinition = "CHAR(36)")
    private String tripId;

    @Column(name = "reassignment_number", nullable = false)
    private int reassignmentNumber;

    @Column(name = "previous_hospital_id", columnDefinition = "CHAR(36)")
    private String previousHospitalId;

    @Column(name = "new_hospital_id", columnDefinition = "CHAR(36)")
    private String newHospitalId;

    @Column(name = "reason", nullable = false, length = 255)
    private String reason;

    @Column(name = "original_eta_minutes")
    private Integer originalEtaMinutes;

    @Column(name = "new_eta_minutes")
    private Integer newEtaMinutes;

    @Column(name = "eta_delta_minutes")
    private Integer etaDeltaMinutes;

    @Column(name = "icu_available_at_new")
    private Boolean icuAvailableAtNew;

    @Column(name = "patient_confirmed", nullable = false)
    private boolean patientConfirmed;

    @Enumerated(EnumType.STRING)
    @Column(name = "reassigned_by_role", nullable = false)
    private ReassignedByRole reassignedByRole;

    @Column(name = "reassigned_by_id", length = 36)
    private String reassignedById;

    @Enumerated(EnumType.STRING)
    @Column(name = "reassignment_type", nullable = false)
    private ReassignmentType reassignmentType;

    @Column(name = "external_hospital_name", length = 200)
    private String externalHospitalName;

    @Column(name = "external_hospital_address", length = 300)
    private String externalHospitalAddress;

    @CreationTimestamp
    @Column(name = "reassigned_at", updatable = false)
    private LocalDateTime reassignedAt;

    @PrePersist
    public void ensureId() {
        if (reassignmentId == null) {
            reassignmentId = UUID.randomUUID().toString();
        }
    }
}
