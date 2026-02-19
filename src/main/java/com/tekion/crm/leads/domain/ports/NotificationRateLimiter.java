package com.tekion.crm.leads.domain.ports;

import com.tekion.crm.leads.domain.notification.NotificationType;

import java.time.Instant;

/**
 * Rate limiter interface for notifications.
 * Enforces limits on notifications per lead per day.
 */
public interface NotificationRateLimiter {

    /**
     * Check if a notification can be sent for a lead.
     *
     * @param leadId the lead ID
     * @param type the notification type
     * @param now the current timestamp
     * @return true if the notification can be sent (under rate limit)
     */
    boolean canSend(String leadId, NotificationType type, Instant now);

    /**
     * Record that a notification was sent.
     * Should be called after successfully sending a notification.
     *
     * @param leadId the lead ID
     * @param type the notification type
     * @param now the current timestamp
     */
    void recordSend(String leadId, NotificationType type, Instant now);
}

