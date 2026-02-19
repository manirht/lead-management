package com.tekion.crm.leads.interfaces.rest.lead;

import com.tekion.crm.leads.domain.notification.NotificationType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * Request DTO for sending notification.
 */
@Data
public class NotificationRequest {

    @NotNull(message = "Notification type is required")
    private NotificationType type;

    private String subject; // Optional, mainly for email

    @NotBlank(message = "Notification body is required")
    private String body;
}

