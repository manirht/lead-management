package com.tekion.crm.leads.domain.scoring;

import com.tekion.crm.leads.domain.lead.*;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for individual scoring rules.
 */
class ScoringRulesTest {

    // SourceQualityRule tests
    @Test
    void sourceQualityRule_shouldScoreReferralHighest() {
        SourceQualityRule rule = new SourceQualityRule();
        Lead lead = createLeadWithSource(LeadSource.REFERRAL);
        
        assertEquals(1.0, rule.evaluate(lead));
    }

    @Test
    void sourceQualityRule_shouldScoreWalkinLowest() {
        SourceQualityRule rule = new SourceQualityRule();
        Lead lead = createLeadWithSource(LeadSource.WALKIN);
        
        assertEquals(0.3, rule.evaluate(lead));
    }

    // VehicleAgeRule tests
    @Test
    void vehicleAgeRule_shouldScoreOldVehicleHighest() {
        VehicleAgeRule rule = new VehicleAgeRule();
        Lead lead = createLeadWithVehicle(2018, null); // 7+ years old
        
        assertEquals(1.0, rule.evaluate(lead));
    }

    @Test
    void vehicleAgeRule_shouldScoreNewVehicleLowest() {
        VehicleAgeRule rule = new VehicleAgeRule();
        Lead lead = createLeadWithVehicle(2024, null); // 1 year old
        
        assertEquals(0.2, rule.evaluate(lead));
    }

    // TradeInValueRule tests
    @Test
    void tradeInValueRule_shouldScoreHighTradeInHighest() {
        TradeInValueRule rule = new TradeInValueRule();
        Lead lead = createLeadWithVehicle(2020, new BigDecimal("15000"));
        
        assertEquals(1.0, rule.evaluate(lead));
    }

    @Test
    void tradeInValueRule_shouldScoreNoTradeInLowest() {
        TradeInValueRule rule = new TradeInValueRule();
        Lead lead = createLeadWithVehicle(2020, null);
        
        assertEquals(0.1, rule.evaluate(lead));
    }

    // EngagementRule tests
    @Test
    void engagementRule_shouldScoreQualifiedHighest() {
        EngagementRule rule = new EngagementRule();
        Lead lead = createLeadWithState(LeadState.QUALIFIED);
        
        assertEquals(1.0, rule.evaluate(lead));
    }

    @Test
    void engagementRule_shouldScoreTerminalStatesZero() {
        EngagementRule rule = new EngagementRule();
        Lead lead = createLeadWithState(LeadState.CONVERTED);
        
        assertEquals(0.0, rule.evaluate(lead));
    }

    // RecencyRule tests
    @Test
    void recencyRule_shouldScoreRecentLeadHighest() {
        RecencyRule rule = new RecencyRule();
        Lead lead = createLeadWithCreatedAt(Instant.now().minus(1, ChronoUnit.HOURS));
        
        assertEquals(1.0, rule.evaluate(lead));
    }

    @Test
    void recencyRule_shouldScoreOldLeadLowest() {
        RecencyRule rule = new RecencyRule();
        Lead lead = createLeadWithCreatedAt(Instant.now().minus(60, ChronoUnit.DAYS));
        
        assertEquals(0.1, rule.evaluate(lead));
    }

    // Helper methods
    private Lead createLeadWithSource(LeadSource source) {
        return Lead.builder()
                .leadId("lead-123")
                .dealerId("dealer-456")
                .source(source)
                .state(LeadState.NEW)
                .createdAt(Instant.now())
                .build();
    }

    private Lead createLeadWithVehicle(int year, BigDecimal tradeIn) {
        return Lead.builder()
                .leadId("lead-123")
                .dealerId("dealer-456")
                .source(LeadSource.WEBSITE)
                .state(LeadState.NEW)
                .vehicleInterest(new VehicleInterest("Toyota", "Camry", year, tradeIn))
                .createdAt(Instant.now())
                .build();
    }

    private Lead createLeadWithState(LeadState state) {
        return Lead.builder()
                .leadId("lead-123")
                .dealerId("dealer-456")
                .source(LeadSource.WEBSITE)
                .state(state)
                .createdAt(Instant.now())
                .build();
    }

    private Lead createLeadWithCreatedAt(Instant createdAt) {
        return Lead.builder()
                .leadId("lead-123")
                .dealerId("dealer-456")
                .source(LeadSource.WEBSITE)
                .state(LeadState.NEW)
                .createdAt(createdAt)
                .build();
    }
}

