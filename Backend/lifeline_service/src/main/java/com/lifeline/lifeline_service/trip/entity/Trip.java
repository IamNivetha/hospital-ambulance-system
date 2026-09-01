package com.lifeline.lifeline_service.trip.entity;

import com.lifeline.lifeline_service.trip.enums.HospitalNetworkStatus;
import com.lifeline.lifeline_service.trip.enums.TripStatus;
import com.lifeline.lifeline_service.trip.enums.AmbulanceAssignmentStatus;
import com.lifeline.lifeline_service.trip.enums.HospitalAssignmentStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "trips")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Trip {

    @Id
    @Column(name = "trip_id", columnDefinition = "CHAR(36)", updatable = false)
    private String tripId;

    @Column(name = "ticket_code", nullable = false, unique = true, length = 20)
    private String ticketCode;

    @Column(name = "request_id", nullable = false, columnDefinition = "CHAR(36)")
    private String requestId;

    @Column(name = "patient_id", nullable = false)
    private Long patientId;

    @Column(name = "driver_id", columnDefinition = "CHAR(36)")
    private String driverId;

    @Column(name = "ambulance_id", columnDefinition = "CHAR(36)")
    private String ambulanceId;

    @Column(name = "hospital_organization_id", columnDefinition = "CHAR(36)")
    private String hospitalOrganizationId;

    @Enumerated(EnumType.STRING)
    @Column(name = "hospital_network_status", nullable = false)
    @Builder.Default
    private HospitalNetworkStatus hospitalNetworkStatus = HospitalNetworkStatus.IN_NETWORK;

    @Column(name = "external_hospital_name", length = 200)
    private String externalHospitalName;

    @Column(name = "external_hospital_address", length = 300)
    private String externalHospitalAddress;

    @Column(name = "external_hospital_phone", length = 20)
    private String externalHospitalPhone;

    @Column(name = "reassignment_count", nullable = false)
    @Builder.Default
    private Byte reassignmentCount = 0;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    @Builder.Default
    private TripStatus status = TripStatus.requested;

    @Enumerated(EnumType.STRING)
    @Column(name = "ambulance_assignment_status")
    private AmbulanceAssignmentStatus ambulanceAssignmentStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "hospital_assignment_status")
    private HospitalAssignmentStatus hospitalAssignmentStatus;

    @Column(name = "fare_amount", precision = 10, scale = 2)
    private BigDecimal fareAmount;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "accepted_at")
    private LocalDateTime acceptedAt;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "contact_attempted", nullable = false)
    @Builder.Default
    private Boolean contactAttempted = false;

    @PrePersist
    public void ensureId() {
        if (tripId == null) {
            tripId = UUID.randomUUID().toString();
        }
    }
}
