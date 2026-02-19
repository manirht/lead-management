package com.tekion.crm.leads.domain.lead;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for Lead entity.
 */
class LeadTest {

    private Lead lead;

    @BeforeEach
    void setUp() {
        lead = Lead.builder()
                .leadId("lead-123")
                .dealerId("dealer-456")
                .tenantId("tenant-789")
                .siteId("site-001")
                .firstName("John")
                .lastName("Doe")
                .email(new Email("john.doe@example.com"))
                .phone(new PhoneCoordinate("+1", "5551234567"))
                .source(LeadSource.WEBSITE)
                .state(LeadState.NEW)
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();
    }

    @Test
    void shouldTransitionFromNewToContacted() {
        lead.transitionTo(LeadState.CONTACTED);
        
        assertEquals(LeadState.CONTACTED, lead.getState());
    }

    @Test
    void shouldTransitionFromContactedToQualified() {
        lead.transitionTo(LeadState.CONTACTED);
        lead.transitionTo(LeadState.QUALIFIED);
        
        assertEquals(LeadState.QUALIFIED, lead.getState());
    }

    @Test
    void shouldTransitionFromQualifiedToConverted() {
        lead.transitionTo(LeadState.CONTACTED);
        lead.transitionTo(LeadState.QUALIFIED);
        lead.transitionTo(LeadState.CONVERTED);
        
        assertEquals(LeadState.CONVERTED, lead.getState());
    }

    @Test
    void shouldTransitionToLostFromAnyNonTerminalState() {
        lead.transitionTo(LeadState.LOST);
        
        assertEquals(LeadState.LOST, lead.getState());
    }

    @Test
    void shouldThrowForInvalidTransition() {
        InvalidStateTransitionException exception = assertThrows(
                InvalidStateTransitionException.class,
                () -> lead.transitionTo(LeadState.CONVERTED)
        );

        assertEquals(LeadState.NEW, exception.getCurrentState());
        assertEquals(LeadState.CONVERTED, exception.getTargetState());
    }

    @Test
    void shouldNotTransitionFromTerminalState() {
        lead.transitionTo(LeadState.LOST);
        
        assertThrows(
                InvalidStateTransitionException.class,
                () -> lead.transitionTo(LeadState.NEW)
        );
    }

    @Test
    void shouldApplyScore() {
        lead.applyScore(85);
        
        assertEquals(85, lead.getScore());
    }

    @Test
    void shouldClampScoreToValidRange() {
        lead.applyScore(150);
        assertEquals(100, lead.getScore());
        
        lead.applyScore(-10);
        assertEquals(0, lead.getScore());
    }

    @Test
    void shouldGetFullName() {
        assertEquals("John Doe", lead.getFullName());
    }
}

