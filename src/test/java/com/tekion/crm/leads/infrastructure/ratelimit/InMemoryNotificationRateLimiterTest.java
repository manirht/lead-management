package com.tekion.crm.leads.infrastructure.ratelimit;

import com.tekion.crm.leads.domain.notification.NotificationType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for InMemoryNotificationRateLimiter.
 */
class InMemoryNotificationRateLimiterTest {

    private InMemoryNotificationRateLimiter rateLimiter;

    @BeforeEach
    void setUp() {
        rateLimiter = new InMemoryNotificationRateLimiter();
    }

    @Test
    void shouldAllowFirstNotification() {
        Instant now = Instant.now();
        
        assertTrue(rateLimiter.canSend("lead-123", NotificationType.EMAIL, now));
    }

    @Test
    void shouldAllowUpToThreeNotificationsPerDay() {
        Instant now = Instant.now();
        String leadId = "lead-123";
        NotificationType type = NotificationType.EMAIL;

        // First three should be allowed
        assertTrue(rateLimiter.canSend(leadId, type, now));
        rateLimiter.recordSend(leadId, type, now);
        
        assertTrue(rateLimiter.canSend(leadId, type, now));
        rateLimiter.recordSend(leadId, type, now);
        
        assertTrue(rateLimiter.canSend(leadId, type, now));
        rateLimiter.recordSend(leadId, type, now);

        // Fourth should be blocked
        assertFalse(rateLimiter.canSend(leadId, type, now));
    }

    @Test
    void shouldTrackDifferentNotificationTypesSeparately() {
        Instant now = Instant.now();
        String leadId = "lead-123";

        // Send 3 emails
        for (int i = 0; i < 3; i++) {
            rateLimiter.recordSend(leadId, NotificationType.EMAIL, now);
        }

        // Email should be blocked
        assertFalse(rateLimiter.canSend(leadId, NotificationType.EMAIL, now));
        
        // SMS should still be allowed
        assertTrue(rateLimiter.canSend(leadId, NotificationType.SMS, now));
    }

    @Test
    void shouldTrackDifferentLeadsSeparately() {
        Instant now = Instant.now();
        NotificationType type = NotificationType.EMAIL;

        // Send 3 to lead-1
        for (int i = 0; i < 3; i++) {
            rateLimiter.recordSend("lead-1", type, now);
        }

        // lead-1 should be blocked
        assertFalse(rateLimiter.canSend("lead-1", type, now));
        
        // lead-2 should still be allowed
        assertTrue(rateLimiter.canSend("lead-2", type, now));
    }

    @Test
    void shouldReturnCorrectCount() {
        Instant now = Instant.now();
        String leadId = "lead-123";
        NotificationType type = NotificationType.SMS;

        assertEquals(0, rateLimiter.getCount(leadId, type, now));
        
        rateLimiter.recordSend(leadId, type, now);
        assertEquals(1, rateLimiter.getCount(leadId, type, now));
        
        rateLimiter.recordSend(leadId, type, now);
        assertEquals(2, rateLimiter.getCount(leadId, type, now));
    }

    @Test
    void shouldClearAllCounters() {
        Instant now = Instant.now();
        rateLimiter.recordSend("lead-1", NotificationType.EMAIL, now);
        rateLimiter.recordSend("lead-2", NotificationType.SMS, now);

        rateLimiter.clear();

        assertEquals(0, rateLimiter.getCount("lead-1", NotificationType.EMAIL, now));
        assertEquals(0, rateLimiter.getCount("lead-2", NotificationType.SMS, now));
    }
}

