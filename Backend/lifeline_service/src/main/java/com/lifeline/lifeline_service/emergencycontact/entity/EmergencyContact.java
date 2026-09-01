package com.lifeline.lifeline_service.emergencycontact.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "emergency_contacts")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmergencyContact {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "contact_id")
    private Long contactId;

    @Column(name = "patient_id", nullable = false)
    private Long patientId;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "relationship", length = 30)
    private String relationship;

    @Column(name = "other_relationship", length = 50)
    private String otherRelationship;

    @Column(name = "phone", nullable = false, length = 20)
    private String phone;

    @Column(name = "priority", nullable = false)
    @Builder.Default
    private Integer priority = 1;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}
