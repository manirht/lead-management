package com.tekion.crm.leads.domain.lead;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for LeadState enum with behavior.
 */
class LeadStateTest {

    @Test
    void shouldIdentifyTerminalStates() {
        assertFalse(LeadState.NEW.isTerminal());
        assertFalse(LeadState.CONTACTED.isTerminal());
        assertFalse(LeadState.QUALIFIED.isTerminal());
        assertTrue(LeadState.CONVERTED.isTerminal());
        assertTrue(LeadState.LOST.isTerminal());
    }

    @Test
    void shouldHaveDisplayNames() {
        assertEquals("New", LeadState.NEW.getDisplayName());
        assertEquals("Contacted", LeadState.CONTACTED.getDisplayName());
        assertEquals("Qualified", LeadState.QUALIFIED.getDisplayName());
        assertEquals("Converted", LeadState.CONVERTED.getDisplayName());
        assertEquals("Lost", LeadState.LOST.getDisplayName());
    }

    // Valid transitions from NEW
    @Test
    void shouldAllowNewToContacted() {
        assertTrue(LeadState.NEW.canTransitionTo(LeadState.CONTACTED));
    }

    @Test
    void shouldAllowNewToLost() {
        assertTrue(LeadState.NEW.canTransitionTo(LeadState.LOST));
    }

    @Test
    void shouldNotAllowNewToQualified() {
        assertFalse(LeadState.NEW.canTransitionTo(LeadState.QUALIFIED));
    }

    @Test
    void shouldNotAllowNewToConverted() {
        assertFalse(LeadState.NEW.canTransitionTo(LeadState.CONVERTED));
    }

    // Valid transitions from CONTACTED
    @Test
    void shouldAllowContactedToQualified() {
        assertTrue(LeadState.CONTACTED.canTransitionTo(LeadState.QUALIFIED));
    }

    @Test
    void shouldAllowContactedToLost() {
        assertTrue(LeadState.CONTACTED.canTransitionTo(LeadState.LOST));
    }

    @Test
    void shouldNotAllowContactedToConverted() {
        assertFalse(LeadState.CONTACTED.canTransitionTo(LeadState.CONVERTED));
    }

    // Valid transitions from QUALIFIED
    @Test
    void shouldAllowQualifiedToConverted() {
        assertTrue(LeadState.QUALIFIED.canTransitionTo(LeadState.CONVERTED));
    }

    @Test
    void shouldAllowQualifiedToLost() {
        assertTrue(LeadState.QUALIFIED.canTransitionTo(LeadState.LOST));
    }

    // Terminal states should not transition
    @Test
    void shouldNotAllowTransitionsFromConverted() {
        assertFalse(LeadState.CONVERTED.canTransitionTo(LeadState.NEW));
        assertFalse(LeadState.CONVERTED.canTransitionTo(LeadState.CONTACTED));
        assertFalse(LeadState.CONVERTED.canTransitionTo(LeadState.QUALIFIED));
        assertFalse(LeadState.CONVERTED.canTransitionTo(LeadState.LOST));
    }

    @Test
    void shouldNotAllowTransitionsFromLost() {
        assertFalse(LeadState.LOST.canTransitionTo(LeadState.NEW));
        assertFalse(LeadState.LOST.canTransitionTo(LeadState.CONTACTED));
        assertFalse(LeadState.LOST.canTransitionTo(LeadState.QUALIFIED));
        assertFalse(LeadState.LOST.canTransitionTo(LeadState.CONVERTED));
    }
}

