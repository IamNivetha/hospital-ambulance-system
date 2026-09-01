package com.lifeline.lifeline_service.organization.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "ngo_details")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NgoDetail {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ngo_id")
    private Long ngoId;

    @Column(name = "organization_id", nullable = false, length = 36, unique = true)
    private String organizationId;

    @Column(name = "legal_entity_type", length = 100)
    private String legalEntityType;

    @Column(name = "registration_number", length = 100)
    private String registrationNumber;

    @Column(name = "year_established")
    private Short yearEstablished;

    @Column(name = "has_12a", nullable = false)
    private boolean has12a;

    @Column(name = "section_12a_number", length = 100)
    private String section12aNumber;

    @Column(name = "has_80g", nullable = false)
    private boolean has80g;

    @Column(name = "section_80g_number", length = 100)
    private String section80gNumber;

    @Column(name = "has_fcra", nullable = false)
    private boolean hasFcra;

    @Column(name = "fcra_number", length = 100)
    private String fcraNumber;

    @Column(name = "contact_person_name", length = 150)
    private String contactPersonName;

    @Column(name = "contact_person_designation", length = 150)
    private String contactPersonDesignation;

    @Column(name = "primary_phone", length = 30)
    private String primaryPhone;

    @Column(name = "alternate_phone", length = 30)
    private String alternatePhone;

    @Column(name = "email", length = 255)
    private String email;

    @Column(name = "website", length = 500)
    private String website;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
