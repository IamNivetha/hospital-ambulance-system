package com.lifeline.lifeline_service.notification.service;

import com.lifeline.lifeline_service.common.exception.ResourceNotFoundException;
import com.lifeline.lifeline_service.common.security.SecurityUtils;
import com.lifeline.lifeline_service.driver.entity.Driver;
import com.lifeline.lifeline_service.driver.repository.DriverRepository;
import com.lifeline.lifeline_service.notification.dto.NotificationResponse;
import com.lifeline.lifeline_service.notification.entity.Notification;
import com.lifeline.lifeline_service.notification.enums.DeliveryStatus;
import com.lifeline.lifeline_service.notification.enums.RecipientType;
import com.lifeline.lifeline_service.notification.enums.SenderType;
import com.lifeline.lifeline_service.notification.repository.NotificationRepository;
import com.lifeline.lifeline_service.organization.entity.Organization;
import com.lifeline.lifeline_service.organization.repository.OrganizationRepository;
import com.lifeline.lifeline_service.patient.entity.Patient;
import com.lifeline.lifeline_service.patient.repository.PatientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final DriverRepository driverRepository;
    private final OrganizationRepository organizationRepository;
    private final PatientRepository patientRepository;

    @Transactional
    public void createNotification(
            SenderType senderType,
            String senderId,
            RecipientType recipientType,
            String recipientId,
            String title,
            String body,
            String notificationType,
            String relatedTripId
    ) {
        Notification notification = Notification.builder()
                .senderType(senderType)
                .senderId(senderId)
                .recipientType(recipientType)
                .recipientId(recipientId)
                .title(title)
                .body(body)
                .notifType(notificationType)
                .relatedTripId(relatedTripId)
                .deliveryStatus(DeliveryStatus.sent)
                .isRead(false)
                .build();
        notificationRepository.save(notification);
    }

    @Transactional(readOnly = true)
    public Page<NotificationResponse> getMyNotifications(Long userId, Pageable pageable) {
        RecipientInfo info = resolveCurrentRecipient(userId);
        return notificationRepository.findByRecipientTypeAndRecipientIdOrderByCreatedAtDesc(
                info.type(), info.id(), pageable).map(this::toResponse);
    }

    @Transactional
    public NotificationResponse markAsRead(Long userId, String notificationId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found: " + notificationId));

        RecipientInfo info = resolveCurrentRecipient(userId);
        if (!notification.getRecipientType().equals(info.type()) || !notification.getRecipientId().equals(info.id())) {
            throw new AccessDeniedException("You do not have permission to access this notification");
        }

        notification.setRead(true);
        return toResponse(notificationRepository.save(notification));
    }

    @Transactional
    public int markAllAsRead(Long userId) {
        RecipientInfo info = resolveCurrentRecipient(userId);
        return notificationRepository.markAllAsRead(info.type(), info.id());
    }

    @Transactional(readOnly = true)
    public long getUnreadCount(Long userId) {
        RecipientInfo info = resolveCurrentRecipient(userId);
        return notificationRepository.countByRecipientTypeAndRecipientIdAndIsReadFalse(info.type(), info.id());
    }

    public record RecipientInfo(RecipientType type, String id) {}

    public RecipientInfo resolveCurrentRecipient(Long userId) {
        if (SecurityUtils.hasRole("SYSTEM_ADMIN")) {
            return new RecipientInfo(RecipientType.admin, String.valueOf(userId));
        } else if (SecurityUtils.hasRole("DRIVER")) {
            Driver driver = driverRepository.findByUserId(userId)
                    .orElseThrow(() -> new ResourceNotFoundException("Driver profile not found"));
            return new RecipientInfo(RecipientType.driver, driver.getDriverId());
        } else if (SecurityUtils.hasRole("AMBULANCE_PROVIDER") || SecurityUtils.hasRole("HOSPITAL_ADMIN")) {
            Organization org = organizationRepository.findByUserId(userId)
                    .orElseThrow(() -> new ResourceNotFoundException("Organization profile not found"));
            return new RecipientInfo(RecipientType.organization, org.getOrganizationId());
        } else {
            Patient patient = patientRepository.findByUserId(userId)
                    .orElseThrow(() -> new ResourceNotFoundException("Patient profile not found"));
            return new RecipientInfo(RecipientType.patient, String.valueOf(patient.getPatientId()));
        }
    }

    private NotificationResponse toResponse(Notification n) {
        return NotificationResponse.builder()
                .notificationId(n.getNotificationId())
                .senderType(n.getSenderType())
                .senderId(n.getSenderId())
                .recipientType(n.getRecipientType())
                .recipientId(n.getRecipientId())
                .title(n.getTitle())
                .body(n.getBody())
                .notifType(n.getNotifType())
                .relatedTripId(n.getRelatedTripId())
                .deliveryStatus(n.getDeliveryStatus())
                .isRead(n.isRead())
                .createdAt(n.getCreatedAt())
                .build();
    }
}
