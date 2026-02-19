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
 * Push notification adapter.
 * Mock implementation for demonstration.
 * In production, would integrate with FCM, APNs, etc.
 */
@Component
@Slf4j
@Order(1)
public class PushNotificationAdapter implements NotificationPort {

    @Override
    public boolean supports(NotificationType type) {
        return type == NotificationType.PUSH;
    }

    @Override
    public NotificationResult send(Notification notification) {
        log.info("Sending push notification to lead: {}", notification.getLeadId());
        log.info("Body: {}", notification.getBody());

        // Simulate successful send
        String messageId = "push-" + UUID.randomUUID().toString().substring(0, 8);
        log.info("Push notification sent successfully. MessageId: {}", messageId);

        return NotificationResult.success(messageId);
    }
}

