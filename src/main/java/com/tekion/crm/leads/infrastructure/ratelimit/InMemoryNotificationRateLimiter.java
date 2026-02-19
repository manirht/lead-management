package com.tekion.crm.leads.infrastructure.ratelimit;

import com.tekion.crm.leads.domain.notification.NotificationType;
import com.tekion.crm.leads.domain.ports.NotificationRateLimiter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * In-memory rate limiter for notifications.
 * Limits notifications to max 3 per lead per day.
 * Key format: leadId:date:notificationType
 * 
 * For production, this would be backed by Redis or database.
 */
@Component
@Slf4j
public class InMemoryNotificationRateLimiter implements NotificationRateLimiter {

    private static final int MAX_PER_DAY = 3;
    private final ConcurrentMap<String, AtomicInteger> counters = new ConcurrentHashMap<>();

    private String key(String leadId, NotificationType type, Instant now) {
        LocalDate date = now.atZone(ZoneId.systemDefault()).toLocalDate();
        return leadId + ":" + date + ":" + type;
    }

    @Override
    public boolean canSend(String leadId, NotificationType type, Instant now) {
        String key = key(leadId, type, now);
        AtomicInteger counter = counters.getOrDefault(key, new AtomicInteger(0));
        boolean canSend = counter.get() < MAX_PER_DAY;
        log.debug("Rate limit check for {}: count={}, canSend={}", key, counter.get(), canSend);
        return canSend;
    }

    @Override
    public void recordSend(String leadId, NotificationType type, Instant now) {
        String key = key(leadId, type, now);
        counters.computeIfAbsent(key, k -> new AtomicInteger(0)).incrementAndGet();
        log.debug("Recorded send for {}: new count={}", key, counters.get(key).get());
    }

    /**
     * Clear all counters (useful for testing).
     */
    public void clear() {
        counters.clear();
    }

    /**
     * Get current count for a lead (useful for testing/monitoring).
     */
    public int getCount(String leadId, NotificationType type, Instant now) {
        String key = key(leadId, type, now);
        return counters.getOrDefault(key, new AtomicInteger(0)).get();
    }
}

