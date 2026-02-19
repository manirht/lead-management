package com.tekion.crm.leads.domain.notification;

import lombok.Value;

/**
 * Notification result value object.
 * Immutable - represents the outcome of a notification send attempt.
 */
@Value
public class NotificationResult {
    boolean success;
    String messageId;
    String errorCode;
    String errorMessage;

    /**
     * Factory method for successful result.
     *
     * @param messageId the message ID from the notification provider
     * @return successful result
     */
    public static NotificationResult success(String messageId) {
        return new NotificationResult(true, messageId, null, null);
    }

    /**
     * Factory method for failure result.
     *
     * @param errorCode error code
     * @param errorMessage error message
     * @return failure result
     */
    public static NotificationResult failure(String errorCode, String errorMessage) {
        return new NotificationResult(false, null, errorCode, errorMessage);
    }

    /**
     * Factory method for rate limit exceeded.
     *
     * @return rate limit failure result
     */
    public static NotificationResult rateLimitExceeded() {
        return failure("RATE_LIMIT_EXCEEDED", "Maximum notifications per day exceeded for this lead");
    }

    /**
     * Factory method for all vendors failed.
     *
     * @return all vendors failed result
     */
    public static NotificationResult allVendorsFailed() {
        return failure("ALL_VENDORS_FAILED", "All notification vendors failed to send");
    }
}

