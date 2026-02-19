package com.tekion.crm.leads.domain.ports;

import com.tekion.crm.leads.domain.notification.Notification;
import com.tekion.crm.leads.domain.notification.NotificationResult;
import com.tekion.crm.leads.domain.notification.NotificationType;

/**
 * Output port for sending notifications.
 * Adapters implement this for different notification channels/vendors.
 */
public interface NotificationPort {

    /**
     * Send a notification.
     *
     * @param notification the notification to send
     * @return the result of the send attempt
     */
    NotificationResult send(Notification notification);

    /**
     * Check if this adapter supports a given notification type.
     *
     * @param type the notification type
     * @return true if this adapter can handle the type
     */
    boolean supports(NotificationType type);
}

