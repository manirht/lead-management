package com.tekion.crm.leads.domain.notification;

import lombok.Builder;
import lombok.Value;

/**
 * Notification value object - represents a notification to be sent.
 * Immutable.
 */
@Value
@Builder
public class Notification {
    String leadId;
    String dealerId;
    NotificationType type;
    String subject; // For email
    String body;
    String recipient; // Email address or phone number depending on type
}

