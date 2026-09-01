package com.lifeline.lifeline_service.preferences.entity;

import com.lifeline.lifeline_service.common.enums.AppRole;
import com.lifeline.lifeline_service.common.enums.RoleConverter;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "privacy_preferences",
        uniqueConstraints = @UniqueConstraint(name = "uq_privacy_user_role", columnNames = {"user_id", "role"}))
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PrivacyPreference {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "privacy_id")
    private Long privacyId;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Convert(converter = RoleConverter.class)
    @Column(name = "role", nullable = false, length = 20)
    private AppRole role;

    @Column(name = "live_location_sharing", nullable = false)
    @Builder.Default
    private Boolean liveLocationSharing = true;

    @Column(name = "share_medical_information", nullable = false)
    @Builder.Default
    private Boolean shareMedicalInformation = true;

    @Column(name = "analytics_enabled", nullable = false)
    @Builder.Default
    private Boolean analyticsEnabled = true;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
