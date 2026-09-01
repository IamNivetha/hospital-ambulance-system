package com.lifeline.lifeline_service.notification.dto;

import com.lifeline.lifeline_service.notification.enums.DeliveryStatus;
import com.lifeline.lifeline_service.notification.enums.RecipientType;
import com.lifeline.lifeline_service.notification.enums.SenderType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationResponse {
    private String notificationId;
    private SenderType senderType;
    private String senderId;
    private RecipientType recipientType;
    private String recipientId;
    private String title;
    private String body;
    private String notifType;
    private String relatedTripId;
    private DeliveryStatus deliveryStatus;
    private boolean isRead;
    private LocalDateTime createdAt;
}
