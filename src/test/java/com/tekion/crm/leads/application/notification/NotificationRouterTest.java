package com.tekion.crm.leads.application.notification;

import com.tekion.crm.leads.domain.notification.Notification;
import com.tekion.crm.leads.domain.notification.NotificationResult;
import com.tekion.crm.leads.domain.notification.NotificationType;
import com.tekion.crm.leads.domain.ports.NotificationPort;
import com.tekion.crm.leads.domain.ports.NotificationRateLimiter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for NotificationRouter.
 */
@ExtendWith(MockitoExtension.class)
class NotificationRouterTest {

    @Mock
    private NotificationPort emailAdapter;

    @Mock
    private NotificationPort smsAdapter;

    @Mock
    private NotificationRateLimiter rateLimiter;

    private NotificationRouter router;

    @BeforeEach
    void setUp() {
        router = new NotificationRouter(List.of(emailAdapter, smsAdapter), rateLimiter);
    }

    @Test
    void shouldRouteEmailNotification() {
        Notification notification = createNotification(NotificationType.EMAIL);
        when(rateLimiter.canSend(any(), any(), any())).thenReturn(true);
        when(emailAdapter.supports(NotificationType.EMAIL)).thenReturn(true);
        when(emailAdapter.send(notification)).thenReturn(NotificationResult.success("msg-123"));

        NotificationResult result = router.route(notification);

        assertTrue(result.isSuccess());
        assertEquals("msg-123", result.getMessageId());
        verify(rateLimiter).recordSend(any(), any(), any());
    }

    @Test
    void shouldRespectRateLimit() {
        Notification notification = createNotification(NotificationType.EMAIL);
        when(rateLimiter.canSend(any(), any(), any())).thenReturn(false);

        NotificationResult result = router.route(notification);

        assertFalse(result.isSuccess());
        assertEquals("RATE_LIMIT_EXCEEDED", result.getErrorCode());
        verify(emailAdapter, never()).send(any());
    }

    @Test
    void shouldFailoverToNextAdapter() {
        Notification notification = createNotification(NotificationType.EMAIL);
        when(rateLimiter.canSend(any(), any(), any())).thenReturn(true);
        when(emailAdapter.supports(NotificationType.EMAIL)).thenReturn(true);
        when(smsAdapter.supports(NotificationType.EMAIL)).thenReturn(true);
        when(emailAdapter.send(notification)).thenReturn(NotificationResult.failure("FAILED", "Primary failed"));
        when(smsAdapter.send(notification)).thenReturn(NotificationResult.success("backup-msg-456"));

        NotificationResult result = router.route(notification);

        assertTrue(result.isSuccess());
        assertEquals("backup-msg-456", result.getMessageId());
    }

    @Test
    void shouldReturnFailureWhenNoAdapterSupports() {
        Notification notification = createNotification(NotificationType.PUSH);
        when(rateLimiter.canSend(any(), any(), any())).thenReturn(true);
        when(emailAdapter.supports(NotificationType.PUSH)).thenReturn(false);
        when(smsAdapter.supports(NotificationType.PUSH)).thenReturn(false);

        NotificationResult result = router.route(notification);

        assertFalse(result.isSuccess());
        assertEquals("NO_ADAPTER", result.getErrorCode());
    }

    @Test
    void shouldReturnFailureWhenAllAdaptersFail() {
        Notification notification = createNotification(NotificationType.EMAIL);
        when(rateLimiter.canSend(any(), any(), any())).thenReturn(true);
        when(emailAdapter.supports(NotificationType.EMAIL)).thenReturn(true);
        when(smsAdapter.supports(NotificationType.EMAIL)).thenReturn(true);
        when(emailAdapter.send(notification)).thenReturn(NotificationResult.failure("FAILED", "Error 1"));
        when(smsAdapter.send(notification)).thenReturn(NotificationResult.failure("FAILED", "Error 2"));

        NotificationResult result = router.route(notification);

        assertFalse(result.isSuccess());
        assertEquals("ALL_VENDORS_FAILED", result.getErrorCode());
    }

    private Notification createNotification(NotificationType type) {
        return Notification.builder()
                .leadId("lead-123")
                .dealerId("dealer-456")
                .type(type)
                .subject("Test Subject")
                .body("Test Body")
                .recipient("test@example.com")
                .build();
    }
}

