package com.lifeline.lifeline_service.email.service;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private final JavaMailSender mailSender;

    @Data
    @AllArgsConstructor
    public static class EmailSendResult {
        private final boolean success;
        private final String errorMessage;
    }

    public EmailSendResult sendApprovalEmail(String toEmail, String organizationName, String organizationId) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(toEmail);
            message.setSubject("Your LIFELINE Organization Registration Has Been Approved");
            message.setText(String.format(
                    "Hello %s,\n\n" +
                    "Your organization registration has been successfully approved by the LIFELINE administrator.\n\n" +
                    "Your Organization ID is:\n\n" +
                    "%s\n\n" +
                    "You can now access and manage your organization through the LIFELINE platform.\n\n" +
                    "Thank you,\n" +
                    "LIFELINE Team",
                    organizationName,
                    organizationId
            ));
            
            mailSender.send(message);
            log.info("Approval email sent successfully to {}", toEmail);
            return new EmailSendResult(true, null);
        } catch (Exception e) {
            log.error("Failed to send approval email to {} for org {}: {}", toEmail, organizationId, e.getMessage());
            return new EmailSendResult(false, e.getMessage());
        }
    }
}
