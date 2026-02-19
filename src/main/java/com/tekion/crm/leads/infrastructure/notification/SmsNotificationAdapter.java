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
 * SMS notification adapter.
 * Mock implementation for demonstration.
 * In production, would integrate with Twilio, Bandwidth, etc.
 */
@Component
@Slf4j
@Order(1) // Primary SMS adapter
public class SmsNotificationAdapter implements NotificationPort {

    @Override
    public boolean supports(NotificationType type) {
        return type == NotificationType.SMS;
    }

    @Override
    public NotificationResult send(Notification notification) {
        log.info("Sending SMS to: {} for lead: {}", 
                notification.getRecipient(), notification.getLeadId());
        log.info("Body: {}", notification.getBody());

        // Simulate successful send
        String messageId = "sms-" + UUID.randomUUID().toString().substring(0, 8);
        log.info("SMS sent successfully. MessageId: {}", messageId);

        return NotificationResult.success(messageId);
    }
}

