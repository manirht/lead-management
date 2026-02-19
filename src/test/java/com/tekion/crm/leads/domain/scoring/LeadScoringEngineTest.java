package com.tekion.crm.leads.domain.scoring;

import com.tekion.crm.leads.domain.lead.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for LeadScoringEngine.
 */
class LeadScoringEngineTest {

    private LeadScoringEngine scoringEngine;

    @BeforeEach
    void setUp() {
        List<ScoringRule> rules = List.of(
                new SourceQualityRule(),
                new VehicleAgeRule(),
                new TradeInValueRule(),
                new EngagementRule(),
                new RecencyRule()
        );
        scoringEngine = new LeadScoringEngine(rules);
    }

    @Test
    void shouldScoreHighQualityLead() {
        Lead lead = createLead(
                LeadSource.REFERRAL,
                LeadState.QUALIFIED,
                2018, // 7+ years old
                new BigDecimal("15000") // High trade-in
        );

        ScoringResult result = scoringEngine.score(lead);

        assertTrue(result.getFinalScore() >= 70, "High quality lead should score >= 70");
        assertEquals(5, result.getBreakdown().size());
    }

    @Test
    void shouldScoreLowQualityLead() {
        Lead lead = createLead(
                LeadSource.WALKIN,
                LeadState.NEW,
                2024, // New vehicle
                null // No trade-in
        );

        ScoringResult result = scoringEngine.score(lead);

        assertTrue(result.getFinalScore() <= 50, "Low quality lead should score <= 50");
    }

    @Test
    void shouldIncludeAllRuleScores() {
        Lead lead = createLead(LeadSource.WEBSITE, LeadState.CONTACTED, 2020, new BigDecimal("5000"));

        ScoringResult result = scoringEngine.score(lead);

        assertTrue(result.getBreakdown().containsKey("sourceQuality"));
        assertTrue(result.getBreakdown().containsKey("vehicleAge"));
        assertTrue(result.getBreakdown().containsKey("tradeInValue"));
        assertTrue(result.getBreakdown().containsKey("engagement"));
        assertTrue(result.getBreakdown().containsKey("recency"));
    }

    @Test
    void shouldReturnScoreBetween0And100() {
        Lead lead = createLead(LeadSource.REFERRAL, LeadState.QUALIFIED, 2015, new BigDecimal("20000"));

        ScoringResult result = scoringEngine.score(lead);

        assertTrue(result.getFinalScore() >= 0);
        assertTrue(result.getFinalScore() <= 100);
    }

    @Test
    void shouldHandleLeadWithNullVehicleInterest() {
        Lead lead = Lead.builder()
                .leadId("lead-123")
                .dealerId("dealer-456")
                .source(LeadSource.PHONE)
                .state(LeadState.NEW)
                .createdAt(Instant.now())
                .build();

        ScoringResult result = scoringEngine.score(lead);

        assertNotNull(result);
        assertTrue(result.getFinalScore() >= 0);
    }

    private Lead createLead(LeadSource source, LeadState state, int vehicleYear, BigDecimal tradeIn) {
        return Lead.builder()
                .leadId("lead-123")
                .dealerId("dealer-456")
                .tenantId("tenant-789")
                .firstName("Test")
                .lastName("User")
                .email(new Email("test@example.com"))
                .phone(new PhoneCoordinate("+1", "5551234567"))
                .source(source)
                .state(state)
                .vehicleInterest(new VehicleInterest("Toyota", "Camry", vehicleYear, tradeIn))
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();
    }
}

