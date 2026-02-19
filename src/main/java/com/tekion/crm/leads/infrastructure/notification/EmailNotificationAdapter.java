package com.tekion.crm.leads.infrastructure.notification;

import com.tekion.crm.leads.domain.notification.Notification;
import com.tekion.crm.leads.domain.notification.NotificationResult;
import com.tekion.crm.leads.domain.notification.NotificationType;
import com.tekion.crm.leads.domain.ports.NotificationPort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Email notification adapter.
 * Mock implementation for demonstration.
 * In production, would integrate with SendGrid, SES, etc.
 */
@Component
@Slf4j
@Order(1) // Primary email adapter
public class EmailNotificationAdapter implements NotificationPort {

    @Override
    public boolean supports(NotificationType type) {
        return type == NotificationType.EMAIL;
    }

    @Override
    public NotificationResult send(Notification notification) {
        log.info("Sending email to: {} for lead: {}", 
                notification.getRecipient(), notification.getLeadId());
        log.info("Subject: {}", notification.getSubject());
        log.info("Body: {}", notification.getBody());

        // Simulate successful send
        String messageId = "email-" + UUID.randomUUID().toString().substring(0, 8);
        log.info("Email sent successfully. MessageId: {}", messageId);

        return NotificationResult.success(messageId);
    }
}

