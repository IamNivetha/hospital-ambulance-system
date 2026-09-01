package com.lifeline.lifeline_service.notification.repository;

import com.lifeline.lifeline_service.notification.entity.Notification;
import com.lifeline.lifeline_service.notification.enums.RecipientType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, String> {

    Page<Notification> findByRecipientTypeAndRecipientIdOrderByCreatedAtDesc(
            RecipientType recipientType, String recipientId, Pageable pageable);

    long countByRecipientTypeAndRecipientIdAndIsReadFalse(
            RecipientType recipientType, String recipientId);

    @Modifying
    @Query("UPDATE Notification n SET n.isRead = true WHERE n.recipientType = :recipientType AND n.recipientId = :recipientId AND n.isRead = false")
    int markAllAsRead(RecipientType recipientType, String recipientId);
}
