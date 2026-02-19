package com.tekion.crm.leads.application.notification;

import com.tekion.crm.leads.domain.notification.Notification;
import com.tekion.crm.leads.domain.notification.NotificationResult;
import com.tekion.crm.leads.domain.ports.NotificationPort;
import com.tekion.crm.leads.domain.ports.NotificationRateLimiter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;

/**
 * Notification router with vendor failover and rate limiting.
 * Routes notifications to appropriate adapters and handles failures.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class NotificationRouter {

    private final List<NotificationPort> notificationPorts;
    private final NotificationRateLimiter rateLimiter;

    /**
     * Route a notification to the appropriate adapter.
     * Implements failover: if one adapter fails, try the next.
     * Respects rate limits.
     *
     * @param notification the notification to send
     * @return the result of the send attempt
     */
    public NotificationResult route(Notification notification) {
        log.info("Routing notification for lead: {}, type: {}", 
                notification.getLeadId(), notification.getType());

        // Check rate limit
        Instant now = Instant.now();
        if (!rateLimiter.canSend(notification.getLeadId(), notification.getType(), now)) {
            log.warn("Rate limit exceeded for lead: {}", notification.getLeadId());
            return NotificationResult.rateLimitExceeded();
        }

        // Find adapters that support this notification type
        List<NotificationPort> supportingPorts = notificationPorts.stream()
                .filter(port -> port.supports(notification.getType()))
                .toList();

        if (supportingPorts.isEmpty()) {
            log.error("No adapter found for notification type: {}", notification.getType());
            return NotificationResult.failure("NO_ADAPTER", 
                    "No adapter supports notification type: " + notification.getType());
        }

        // Try each adapter in order (failover)
        for (NotificationPort port : supportingPorts) {
            try {
                NotificationResult result = port.send(notification);
                if (result.isSuccess()) {
                    log.info("Notification sent successfully via {}: messageId={}", 
                            port.getClass().getSimpleName(), result.getMessageId());
                    rateLimiter.recordSend(notification.getLeadId(), notification.getType(), now);
                    return result;
                }
                log.warn("Adapter {} failed: {}", port.getClass().getSimpleName(), result.getErrorMessage());
            } catch (Exception e) {
                log.error("Adapter {} threw exception: {}", port.getClass().getSimpleName(), e.getMessage());
            }
        }

        log.error("All adapters failed for notification to lead: {}", notification.getLeadId());
        return NotificationResult.allVendorsFailed();
    }
}

