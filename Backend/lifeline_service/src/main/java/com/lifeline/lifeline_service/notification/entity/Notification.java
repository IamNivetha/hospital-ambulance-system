package com.lifeline.lifeline_service.notification.entity;

import com.lifeline.lifeline_service.notification.enums.DeliveryStatus;
import com.lifeline.lifeline_service.notification.enums.RecipientType;
import com.lifeline.lifeline_service.notification.enums.SenderType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "notifications")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Notification {

    @Id
    @Column(name = "notification_id", columnDefinition = "CHAR(36)", updatable = false)
    private String notificationId;

    @Enumerated(EnumType.STRING)
    @Column(name = "sender_type", nullable = false)
    private SenderType senderType;

    @Column(name = "sender_id", nullable = false, length = 36)
    private String senderId;

    @Enumerated(EnumType.STRING)
    @Column(name = "recipient_type", nullable = false)
    private RecipientType recipientType;

    @Column(name = "recipient_id", nullable = false, length = 36)
    private String recipientId;

    @Column(name = "title", nullable = false, length = 150)
    private String title;

    @Column(name = "body", columnDefinition = "TEXT")
    private String body;

    @Column(name = "notif_type", length = 30)
    private String notifType;

    @Column(name = "related_trip_id", columnDefinition = "CHAR(36)")
    private String relatedTripId;

    @Enumerated(EnumType.STRING)
    @Column(name = "delivery_status", nullable = false)
    private DeliveryStatus deliveryStatus;

    @Column(name = "is_read", nullable = false)
    private boolean isRead;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    public void ensureId() {
        if (notificationId == null) {
            notificationId = UUID.randomUUID().toString();
        }
        if (deliveryStatus == null) {
            deliveryStatus = DeliveryStatus.queued;
        }
    }
}
